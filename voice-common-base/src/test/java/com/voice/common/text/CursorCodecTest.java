package com.voice.common.text;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * @author scx
 */
class CursorCodecTest {
    @Test
    void roundTrip() {
        LocalDateTime time = LocalDateTime.of(2026, 12, 3, 8, 0, 1);
        String encoded = CursorCodec.encode(time, 42);
        CursorCodec.Cursor cursor = CursorCodec.decode(encoded);
        assertEquals(time.toInstant(ZoneOffset.ofHours(3)).toEpochMilli(), cursor.millis());
        assertEquals(42, cursor.id());
        assertNull(CursorCodec.decode(" "));
    }
}
