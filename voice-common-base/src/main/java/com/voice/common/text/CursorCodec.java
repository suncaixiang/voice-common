package com.voice.common.text;

import com.voice.common.error.BizException;
import com.voice.common.error.ErrorCode;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Base64;

/**
 * 游标分页。墙上时间按 UTC+3 换算成纪元毫秒，再和主键一起做 base64url。
 *
 * @author scx
 */
public final class CursorCodec {
    private CursorCodec() {
    }

    /**
     * 游标里的时间和主键。
     *
     * @author scx
     */
    public record Cursor(
            /** 业务时间换算成的纪元毫秒，时区是 GMT+3。 */
            long millis,
            /** 同一毫秒内的主键，用来区分先后。 */
            long id) {
        public LocalDateTime time() {
            return LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneOffset.ofHours(3));
        }
    }

    public static String encode(LocalDateTime time, long id) {
        // 业务时间是 GMT+3，先换成纪元毫秒，和库里的墙上时间对齐。
        long millis = time.toInstant(ZoneOffset.ofHours(3)).toEpochMilli();
        String raw = millis + ":" + id;
        // 无填充 base64url，游标可以放进查询参数。
        return Base64.getUrlEncoder().withoutPadding().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }

    public static Cursor decode(String cursor) {
        // 空游标是首页，不是参数错误。
        if (cursor == null || cursor.isBlank()) {
            return null;
        }
        try {
            String raw = new String(Base64.getUrlDecoder().decode(cursor), StandardCharsets.UTF_8);
            int split = raw.indexOf(':');
            // 冒号必须夹在毫秒和主键中间，缺任一侧都是坏游标。
            if (split <= 0 || split == raw.length() - 1) {
                throw new IllegalArgumentException("cursor");
            }
            return new Cursor(Long.parseLong(raw.substring(0, split)), Long.parseLong(raw.substring(split + 1)));
        } catch (RuntimeException ex) {
            // 解码、格式、数字任一失败都是 40000，不把解析细节给客户端。
            throw new BizException(ErrorCode.BAD_REQUEST, "分页游标不正确");
        }
    }
}
