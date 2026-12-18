package com.voice.infrastructure.redis;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.redisson.client.protocol.Decoder;
import org.redisson.client.protocol.Encoder;
import org.redisson.codec.TypedJsonJacksonCodec;

import java.io.IOException;

/**
 * 可回源的对象缓存专用编解码器，沿用已有 JSON 格式，禁止写入 Java 类名。
 *
 * @author scx
 */
final class CacheValueCodec extends TypedJsonJacksonCodec {
    /** 仅将内容格式错误视为未命中，连接、超时等故障仍由 Redisson 报告。 */
    private final Decoder<Object> decoder = (buffer, state) -> {
        try {
            return super.getValueDecoder().decode(buffer, state);
        } catch (JsonProcessingException ex) {
            // 在解码边界处理坏数据，避免底层异常携带原始报文进入日志。
            return null;
        }
    };

    /** 写入失败必须中断，避免异常链泄露待缓存的字段值。 */
    private final Encoder encoder = value -> {
        try {
            return super.getValueEncoder().encode(value);
        } catch (JsonProcessingException ex) {
            throw encodingFailure(ex);
        }
    };

    /** 绑定单个对象的目标类型。 */
    CacheValueCodec(Class<?> type, ObjectMapper json) {
        super(type, json);
    }

    /** 保留列表等泛型的实际元素类型。 */
    CacheValueCodec(TypeReference<?> type, ObjectMapper json) {
        super(type, json);
    }

    /** 保留具体失败位置以便定位问题，去掉可能带原始值的异常消息和原因链。 */
    private static IOException encodingFailure(JsonProcessingException cause) {
        IOException failure = new IOException("缓存序列化失败，异常类型 " + cause.getClass().getSimpleName());
        failure.setStackTrace(cause.getStackTrace());
        return failure;
    }

    @Override
    protected void init(ObjectMapper mapper) {
        // Redisson 已复制应用的映射器。保留原字段可见性和空值策略，仅拒绝多个根值。
        mapper.enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
    }

    @Override
    public Decoder<Object> getValueDecoder() {
        return decoder;
    }

    @Override
    public Encoder getValueEncoder() {
        return encoder;
    }
}
