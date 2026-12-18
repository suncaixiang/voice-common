package com.voice.common.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 不透明 Token 的生成和哈希。不包含登录会话规则。
 *
 * @author scx
 */
public final class TokenCodec {
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();

    private TokenCodec() {
    }

    /** 保留原有调用入口，新接入端直接使用 BearerTokens。 */
    public static String bearer(String header) {
        return BearerTokens.parse(header);
    }

    /**
     * 256 位随机数，Base64 URL 编码，不带填充。
     */
    public static String newToken(SecureRandom random) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return ENCODER.encodeToString(bytes);
    }

    /**
     * 只接受 43 位 Base64 URL 字符。
     */
    public static boolean acceptable(String token) {
        // 32 字节无填充 base64url 固定 43 位，长度不对直接拒绝。
        if (token == null || token.length() != 43) {
            return false;
        }
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            boolean ok = (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '-' || c == '_';
            // +、/、= 不是 URL 安全字符，不能当 Token。
            if (!ok) {
                return false;
            }
        }
        return true;
    }

    /**
     * SHA-256，十六进制。日志里最多用前几位。
     */
    public static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder(digest.length * 2);
            for (byte value : digest) {
                // 高低四位分开写，避免十六进制丢掉前导 0。
                builder.append(Character.forDigit((value >> 4) & 0xF, 16));
                builder.append(Character.forDigit(value & 0xF, 16));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException ex) {
            // SHA-256 是 JDK 必带算法，缺了说明运行环境不可用。
            throw new IllegalStateException(ex);
        }
    }
}
