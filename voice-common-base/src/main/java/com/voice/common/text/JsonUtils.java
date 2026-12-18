package com.voice.common.text;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 复用调用方的 Jackson 配置，统一 JSON 文本读写和异常脱敏。
 *
 * @author scx
 */
public final class JsonUtils {
    private JsonUtils() {
    }

    /** 读取必须存在的协议数据，空值和损坏的报文均视为解析失败。 */
    public static <T> T readRequired(ObjectMapper json, String text, Class<T> type) {
        try {
            T result = read(json, text, json.constructType(type));
            // 必需的协议结果为空时，不能按正常的未命中继续处理。
            if (result == null) {
                throw new IllegalStateException("JSON 结果为空，目标类型 " + type.getSimpleName());
            }
            return result;
        } catch (JsonProcessingException ex) {
            throw failure("JSON 解析失败，目标类型 " + type.getSimpleName(), ex);
        }
    }

    /** 读取允许丢弃或回源的数据，空值和损坏的报文均返回空。 */
    public static <T> T readOrNull(ObjectMapper json, String text, Class<T> type) {
        return readOrNull(json, text, json.constructType(type));
    }

    /** 保留列表等泛型中的元素类型，缓存无法解析时允许调用方重新加载。 */
    public static <T> T readOrNull(ObjectMapper json, String text, TypeReference<T> type) {
        return readOrNull(json, text, json.constructType(type));
    }

    /** 仅对可恢复的数据忽略格式错误，调用方仍负责处理缓存未命中或丢帧。 */
    private static <T> T readOrNull(ObjectMapper json, String text, JavaType type) {
        try {
            return read(json, text, type);
        } catch (JsonProcessingException ex) {
            return null;
        }
    }

    /** 读取单条完整报文，将树模型的 JSON 空节点与普通对象的空值统一处理。 */
    private static <T> T read(ObjectMapper json, String text, JavaType type) throws JsonProcessingException {
        if (text == null || text.isBlank()) {
            return null;
        }
        // 每条消息只能有一个根值。只配置本次读取，不修改全局 ObjectMapper。
        T value = json.readerFor(type).with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS).readValue(text);
        return value instanceof JsonNode node && node.isNull() ? null : value;
    }

    /** 生成完整 JSON 文本，失败时阻止写入缓存或发送消息。 */
    public static String write(ObjectMapper json, Object value) {
        try {
            return json.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw failure("JSON 序列化失败", ex);
        }
    }

    /** Jackson 异常可能包含字段原值，异常链仅保留安全的错误分类。 */
    private static IllegalStateException failure(String message, JsonProcessingException ex) {
        return new IllegalStateException(message + "，异常类型 " + ex.getClass().getSimpleName());
    }
}
