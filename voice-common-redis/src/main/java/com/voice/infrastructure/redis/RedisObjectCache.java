package com.voice.infrastructure.redis;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.voice.common.transaction.AfterCommit;
import com.voice.infrastructure.config.VoiceProperties;
import jakarta.annotation.Resource;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.Codec;
import org.springframework.stereotype.Component;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * 可回源的版本化对象缓存。由 Redisson 读写指定类型，更新提交后隔离旧查询的回填。
 *
 * @author scx
 */
@Component
public class RedisObjectCache {
    /** 复用应用连接，保留其他 Redis 业务的默认字符串编码。 */
    @Resource
    private RedissonClient redis;
    /** 复用应用的日期、字段命名等映射约定。 */
    @Resource
    private ObjectMapper json;
    /** 缓存有效期及异常配置的默认值。 */
    @Resource
    private VoiceProperties properties;
    /** 每种完整类型只构建一次编解码器，业务键和版本号不参与缓存。 */
    private final Map<Type, Codec> codecs = new ConcurrentHashMap<>();

    /** 仅共享同版同类型的加载信号，不在线程之间传递可变配置对象。 */
    private final Map<LoadKey, CompletableFuture<Boolean>> loading = new ConcurrentHashMap<>();
    /** 提交后的失效重试独立于业务写入。 */
    private final CacheInvalidation invalidation = new CacheInvalidation();

    /**
     * 编解码器按完整类型复用，版本键避免新请求等待旧加载。
     *
     * @author scx
     */
    private record LoadKey(String key, Codec codec) {
    }

    /** 读取单个对象，未命中或旧值损坏时调用数据源。 */
    public <T> T getOrLoad(String key, Class<T> type, Supplier<T> load) {
        Codec codec = codecs.computeIfAbsent(type, ignored -> new CacheValueCodec(type, json));
        return read(key, codec, load);
    }

    /** 读取列表等泛型对象，完整类型用于区分不同的列表元素。 */
    public <T> T getOrLoad(String key, TypeReference<T> type, Supplier<T> load) {
        Codec codec = codecs.computeIfAbsent(type.getType(), ignored -> new CacheValueCodec(type, json));
        return read(key, codec, load);
    }

    /** 查询和回填固定使用同一个版本，避免迟到的旧查询覆盖新数据。 */
    private <T> T read(String key, Codec codec, Supplier<T> load) {
        long version = redis.getAtomicLong(key + ":version").get();
        RBucket<T> bucket = redis.getBucket(versioned(key, version), codec);
        T cached = bucket.get();
        if (cached != null) {
            return cached;
        }
        // 写事务已有自己的可见性和锁，禁止等待其他事务或把旧快照填入共享版本。
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            return load.get();
        }
        LoadKey slot = new LoadKey(versioned(key, version), codec);
        var signal = new CompletableFuture<Boolean>();
        var current = loading.putIfAbsent(slot, signal);
        if (current != null) {
            return await(key, codec, load, current);
        }
        try {
            // 在首次未命中到登记之间，上一轮回填可能刚刚完成。
            T value = bucket.get();
            if (value == null) {
                value = load.get();
                if (value != null) {
                    bucket.set(value, properties.getCache().getTtl());
                }
            }
            signal.complete(value != null);
            return value;
        } catch (RuntimeException ex) {
            signal.completeExceptionally(ex);
            throw ex;
        } finally {
            loading.remove(slot, signal);
        }
    }

    /** 收到信号后重新定位版本。等待中被清除时仅回源一次，不递归等待。 */
    private <T> T await(String key, Codec codec, Supplier<T> load, CompletableFuture<Boolean> signal) {
        try {
            if (!signal.join()) {
                return null;
            }
        } catch (CompletionException ex) {
            throw original(ex);
        }
        long current = redis.getAtomicLong(key + ":version").get();
        T value = redis.<T>getBucket(versioned(key, current), codec).get();
        return value == null ? load.get() : value;
    }

    /** 等待者保留首个加载者的业务异常及原始堆栈。 */
    private static RuntimeException original(CompletionException error) {
        return error.getCause() instanceof RuntimeException cause ? cause : error;
    }

    /** 提交后独立处理每个配置键，回滚时不切换版本。 */
    public void clear(String key) {
        clear(key, null);
    }

    /** 版本切换成功后再通知读取方。回调按键合并重试，须幂等且不依赖原请求上下文。 */
    public void clear(String key, Runnable onInvalidated) {
        AfterCommit.run(() -> invalidation.advance(redis, key, 0, onInvalidated));
    }

    /** 应用停止时取消尚未到期的重试，旧桶保留原有 TTL。 */
    @jakarta.annotation.PreDestroy
    void shutdown() {
        invalidation.shutdown();
    }

    /** 初始版本复用原键，旧版本迟到的回填由有效期回收。 */
    static String versioned(String key, long version) {
        return version == 0 ? key : key + ":v" + version;
    }
}
