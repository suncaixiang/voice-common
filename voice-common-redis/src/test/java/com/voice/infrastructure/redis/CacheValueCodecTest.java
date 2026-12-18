package com.voice.infrastructure.redis;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.voice.common.text.JsonUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 核对对象缓存与原有文本的双向兼容性、失败回源和异常脱敏。
 *
 * @author scx
 */
class CacheValueCodecTest {
    /** 自定义字段名可以发现编解码器绕过应用配置的问题。 */
    private final ObjectMapper json = new ObjectMapper().setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);

    /**
     * 验证属性命名、空字段和列表元素类型的缓存样例。
     *
     * @author scx
     */
    private record Entry(String displayName, Integer sort) {
    }

    /** 旧实例可读新值，新实例可读旧值，泛型元素保持原类型。 */
    @Test
    void keepsTypedListAndExistingJsonFormat() throws IOException {
        var type = new TypeReference<List<Entry>>() { };
        var codec = new CacheValueCodec(type, json);
        var value = List.of(new Entry("示例", null));
        String legacy = JsonUtils.write(json, value);
        assertEquals(value, decode(codec, legacy));

        ByteBuf encoded = codec.getValueEncoder().encode(value);
        try {
            String text = encoded.toString(StandardCharsets.UTF_8);
            assertEquals(legacy, text);
            assertEquals(value, JsonUtils.readOrNull(json, text, type));
        } finally {
            encoded.release();
        }
        assertFalse(json.isEnabled(DeserializationFeature.FAIL_ON_TRAILING_TOKENS));
    }

    /** 旧行协议、坏值和多余的根值不能当作有效对象。 */
    @Test
    void treatsOnlyUnreadableValuesAsMisses() throws IOException {
        var codec = new CacheValueCodec(Entry.class, json);
        assertEquals(new Entry("正常", 1), decode(codec, "{\"display_name\":\"正常\",\"sort\":1}"));
        for (String bad : List.of("", "旧值\n旧值", "{", "null", "{} {}", "{\"sort\":\"private-value\"}")) {
            assertNull(decode(codec, bad));
        }
    }

    /** 序列化错误应中断写入且不保留 Jackson 的原始异常。 */
    @Test
    void propagatesWriteFailureWithoutPayload() {
        var codec = new CacheValueCodec(Object.class, json);
        IOException failure = assertThrows(IOException.class, () -> codec.getValueEncoder().encode(new Object()));
        assertNull(failure.getCause());
    }

    /** 与 Redisson 一样在解码结束后释放入站缓冲区。 */
    private static Object decode(CacheValueCodec codec, String text) throws IOException {
        ByteBuf buffer = Unpooled.copiedBuffer(text, StandardCharsets.UTF_8);
        try {
            return codec.getValueDecoder().decode(buffer, null);
        } finally {
            buffer.release();
        }
    }
}
