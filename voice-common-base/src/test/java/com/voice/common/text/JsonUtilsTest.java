package com.voice.common.text;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证 JSON 读写、必需结果校验、容错读取和异常脱敏。
 *
 * @author scx
 */
class JsonUtilsTest {
    /** 每个用例独立设置映射规则，避免修改其他用例使用的实例。 */
    private final ObjectMapper json = new ObjectMapper();

    /** 空列表属于有效结果，损坏的内容才需要回源。 */
    @Test
    void readsTypedListsAndFallsBackOnCorruptInput() {
        var type = new TypeReference<List<Long>>() { };
        String text = JsonUtils.write(json, List.of(7L));
        assertEquals(List.of(7L), JsonUtils.readOrNull(json, text, type));
        assertEquals(List.of(), JsonUtils.readOrNull(json, "[]", type));
        assertNull(JsonUtils.readOrNull(json, "敏感\n词", type));
        assertNull(JsonUtils.readOrNull(json, "{", String.class));
        assertNull(JsonUtils.readOrNull(json, " ", String.class));
    }

    /** 区分允许为空的缓存和必须存在的脚本结果，包括树模型的空节点。 */
    @Test
    void rejectsMissingOrIncompleteRequiredValues() {
        assertThrows(IllegalStateException.class, () -> JsonUtils.readRequired(json, null, String.class));
        assertThrows(IllegalStateException.class, () -> JsonUtils.readRequired(json, " ", String.class));
        assertThrows(IllegalStateException.class, () -> JsonUtils.readRequired(json, "null", JsonNode.class));
        assertThrows(IllegalStateException.class, () -> JsonUtils.readRequired(json, "1 2", Integer.class));
        assertNull(JsonUtils.readOrNull(json, null, String.class));
        assertNull(JsonUtils.readOrNull(json, "null", String.class));
        assertNull(JsonUtils.readOrNull(json, "1 2", Integer.class));
    }

    /** 读取沿用服务端已有的反序列化配置，局部严格校验不会改变全局设置。 */
    @Test
    void honorsMapperSettingsWithoutChangingThem() {
        json.enable(DeserializationFeature.USE_LONG_FOR_INTS);
        assertEquals(12L, JsonUtils.readRequired(json, "12", Number.class));
        assertFalse(json.isEnabled(DeserializationFeature.FAIL_ON_TRAILING_TOKENS));
    }

    /** 原始值可能包含会话标识，不能随异常链进入日志。 */
    @Test
    void omitsPayloadAndOriginalCauseFromFailures() {
        var failure = assertThrows(IllegalStateException.class,
                () -> JsonUtils.readRequired(json, "\"private-value\"", Integer.class));
        assertTrue(failure.getMessage().contains("Integer"));
        assertFalse(failure.getMessage().contains("private-value"));
        assertNull(failure.getCause());
        assertNull(assertThrows(IllegalStateException.class, () -> JsonUtils.write(json, new Object())).getCause());
    }
}
