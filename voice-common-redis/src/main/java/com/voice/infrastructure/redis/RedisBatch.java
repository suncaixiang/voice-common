package com.voice.infrastructure.redis;

import org.redisson.api.RedissonClient;
import java.util.function.LongFunction;

/**
 * 多实例定时扫描按任务互斥执行，只有成功返回才能推进共享游标。
 *
 * @author scx
 */
public final class RedisBatch {
    private RedisBatch() {
    }

    /** 处理一个批次。返回空表示已到末尾，下一轮从头开始。 */
    public static void scan(RedissonClient redis, String key, LongFunction<Long> batch) {
        DistributedLockExecutor.tryExecute(redis, key + ":lock", held -> {
            var cursor = redis.getAtomicLong(key + ":cursor");
            long start = cursor.get();
            Long next = batch.apply(start);
            // 长任务可能失去锁，避免覆盖另一实例已经推进的游标。
            if (held.getAsBoolean()) {
                cursor.compareAndSet(start, next == null ? 0L : next);
            }
            return null;
        }, () -> null);
    }
}
