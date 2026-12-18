package com.voice.infrastructure.redis;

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
        T value = load.get();
        // 空列表也是有效结果。数据源缺失时不写空值，避免误删并发回填的有效数据。
        if (value != null) {
            bucket.set(value, properties.getCache().getTtl());
        }
        return value;
    }

    /** 提交后切换版本，只删除本次被替换的键，回滚时仍使用原缓存。 */
    public void clear(String key) {
        AfterCommit.run(() -> {
            long previous = redis.getAtomicLong(key + ":version").getAndIncrement();
            redis.getKeys().delete(versioned(key, previous));
        });
    }

    /** 初始版本复用原键，旧版本迟到的回填由有效期回收。 */
    private static String versioned(String key, long version) {
        return version == 0 ? key : key + ":v" + version;
    }
}
