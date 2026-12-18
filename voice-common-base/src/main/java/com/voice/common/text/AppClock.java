package com.voice.common.text;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * 业务时间固定为 UTC+3。
 *
 * @author scx
 */
public final class AppClock {
    public static final ZoneOffset ZONE = ZoneOffset.ofHours(3);

    private AppClock() {
    }

    public static LocalDateTime now() {
        return LocalDateTime.now(ZONE);
    }

    public static LocalDate today() {
        return LocalDate.now(ZONE);
    }
}
