package com.voice.common.api;

import com.voice.common.text.CursorCodec;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * 名单默认 20 条，最多 50。多取一条用来拼下一页游标。
 *
 * @author scx
 */
class CursorPagesTest {
    @Test
    void sizeCapsAtFifty() {
        assertEquals(20, CursorPages.size(null));
        assertEquals(1, CursorPages.size(0));
        assertEquals(50, CursorPages.size(80));
        assertEquals(30, CursorPages.size(30));
    }

    @Test
    void fetchSizeTakesOneExtra() {
        assertEquals(21, CursorPages.fetchSize(20));
    }

    @Test
    void decodeBlankIsHomePage() {
        assertNull(CursorPages.decode(null));
        assertNull(CursorPages.decode(" "));
    }

    @Test
    void extraRowBecomesNextCursor() {
        LocalDateTime time = LocalDateTime.of(2026, 12, 9, 12, 0);
        List<Long> rows = List.of(1L, 2L, 3L);
        List<Long> pageRows = CursorPages.pageRows(rows, 2);
        assertEquals(2, pageRows.size());
        assertEquals(2L, pageRows.get(1));
        PageResult<Long> page = CursorPages.page(rows.size(), 2, time, 2L, pageRows);
        assertEquals(2, page.items().size());
        CursorCodec.Cursor cursor = CursorCodec.decode(page.nextCursor());
        assertEquals(2L, cursor.id());
        assertEquals(time, cursor.time());
        assertNull(CursorPages.page(pageRows.size(), 2, time, 2L, pageRows).nextCursor());
    }

    @Test
    void pageRowsWithoutExtraKeepsOriginal() {
        List<Long> rows = List.of(1L, 2L);
        assertSame(rows, CursorPages.pageRows(rows, 2));
    }

    @Test
    void lastOfEmptyIsNull() {
        assertNull(CursorPages.last(List.of()));
        assertEquals(2L, CursorPages.last(List.of(1L, 2L)));
    }

    @Test
    void timeAndIdOfHomePageAreNull() {
        assertNull(CursorPages.time(null));
        assertNull(CursorPages.id(null));
        CursorCodec.Cursor cursor = CursorCodec.decode(CursorCodec.encode(
                LocalDateTime.of(2026, 12, 9, 12, 0), 7L));
        assertEquals(LocalDateTime.of(2026, 12, 9, 12, 0), CursorPages.time(cursor));
        assertEquals(7L, CursorPages.id(cursor));
    }

    @Test
    void pageUsesLastRowTimeAndId() {
        LocalDateTime time = LocalDateTime.of(2026, 12, 9, 12, 0);
        List<CursorRow> rows = List.of(new CursorRow(1L, time), new CursorRow(2L, time), new CursorRow(3L, time));
        List<CursorRow> pageRows = CursorPages.pageRows(rows, 2);
        PageResult<Long> page = CursorPages.page(rows.size(), 2, pageRows, CursorRow::created, CursorRow::id, List.of(1L, 2L));
        CursorCodec.Cursor cursor = CursorCodec.decode(page.nextCursor());
        assertEquals(2L, cursor.id());
        assertEquals(time, cursor.time());
    }

    private record CursorRow(long id, LocalDateTime created) {
    }
}
