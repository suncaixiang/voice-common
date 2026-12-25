package com.voice.infrastructure.redis;

import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import java.time.Instant;
import java.util.concurrent.RejectedExecutionException;

/**
 * 已提交配置的版本切换。仅失败时按键安排有限重试，不重放业务事务。
 *
 * @author scx
 */
final class CacheInvalidation {
    /** 不记录缓存内容和异常原文。 */
    private static final Logger LOG = LoggerFactory.getLogger(CacheInvalidation.class);
    /** 短时故障退避秒数。 */
    private static final int[] DELAYS = {1, 5, 30};
    /** 每个配置键同一时刻最多一项待唤醒工作。 */
    private final Set<String> waiting = ConcurrentHashMap.newKeySet();
    /** 只在首次失败时启动线程，后台无需启用定时扫描。 */
    private final ThreadPoolTaskScheduler retries = new ThreadPoolTaskScheduler();

    CacheInvalidation() {
        retries.setThreadNamePrefix("cache-invalidation-");
        retries.setExecuteExistingDelayedTasksAfterShutdownPolicy(false);
        retries.initialize();
    }

    /** 版本切换失败才需要重试。超时后多推进一次版本不会恢复旧值。 */
    void advance(RedissonClient redis, String key, int attempt, Runnable onInvalidated) {
        long previous;
        try {
            previous = redis.getAtomicLong(key + ":version").getAndIncrement();
        } catch (RuntimeException ex) {
            LOG.warn("配置版本切换失败 key={} attempt={} type={}", key, attempt, ex.getClass().getSimpleName());
            retry(key, attempt, () -> advance(redis, key, attempt + 1, onInvalidated));
            return;
        }
        try {
            redis.getKeys().delete(RedisObjectCache.versioned(key, previous));
        } catch (RuntimeException ex) {
            // 新请求已读新版本，旧桶只需等待自然过期。
            LOG.warn("旧配置清理失败 key={} type={}", key, ex.getClass().getSimpleName());
        }
        if (onInvalidated != null) {
            // 已恢复的缓存切换不消耗通知的重试次数。
            notifyReaders(key, 0, onInvalidated);
        }
    }

    /** 通知失败只重发通知，不重复切换缓存版本，也不影响已提交的业务结果。 */
    private void notifyReaders(String key, int attempt, Runnable onInvalidated) {
        try {
            onInvalidated.run();
        } catch (RuntimeException ex) {
            LOG.warn("配置更新通知失败 key={} attempt={} type={}", key, attempt, ex.getClass().getSimpleName());
            // 通知和版本切换必须独立合并，否则通知重试可能吞掉后续版本切换。
            retry("notify:" + key, attempt, () -> notifyReaders(key, attempt + 1, onInvalidated));
        }
    }

    /** 执行前先移除登记，防止执行期间提交的下一次失效被吞掉。 */
    private void retry(String key, int attempt, Runnable task) {
        if (attempt >= DELAYS.length || !waiting.add(key)) {
            return;
        }
        try {
            retries.schedule(() -> {
                waiting.remove(key);
                task.run();
            }, Instant.now().plusSeconds(DELAYS[attempt]));
        } catch (RejectedExecutionException ex) {
            waiting.remove(key);
            LOG.warn("配置重试已停止 key={}", key);
        }
    }

    /** 关闭本机延迟任务。 */
    void shutdown() {
        retries.shutdown();
    }
}
