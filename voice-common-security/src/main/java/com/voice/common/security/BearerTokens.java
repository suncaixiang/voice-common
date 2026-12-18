package com.voice.common.security;

/**
 * 解析 Authorization 请求头，只处理凭证格式，各端自行决定缺失时的访问权限。
 *
 * @author scx
 */
public final class BearerTokens {
    private BearerTokens() {
    }

    /** 统一解析授权头，缺失与格式错误由各端映射到对应业务码。 */
    public static String parse(String header) {
        if (header == null || header.isBlank()) {
            return null;
        }
        // 空串表示提供了凭证但不可用，不得降级为匿名请求。
        String token = header.regionMatches(true, 0, "Bearer ", 0, 7) ? header.substring(7).trim() : "";
        return TokenCodec.acceptable(token) ? token : "";
    }
}
