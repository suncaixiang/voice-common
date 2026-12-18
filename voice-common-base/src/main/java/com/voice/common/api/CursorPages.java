package com.voice.common.api;

import com.voice.common.text.CursorCodec;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;

/**
 * App 游标分页。默认 20，最大 50。多取一条用来判断有没有下一页。
 *
 * @author scx
 */
public final class CursorPages {
    private CursorPages() {
    }

    /**
     * 本页条数。空则 20，最大 50。
     *
     * @param size 客户端要的条数
     * @return 实际条数
     */
    public static int size(Integer size) {
        // 客户端没传条数时用默认 20。
        if (size == null) {
            return 20;
        }
        // 0 或负数查不出数据，保底 1 条。
        if (size < 1) {
            return 1;
        }
        // 超过 50 一次查出过多。
        return Math.min(size, 50);
    }

    /**
     * 查询条数。比本页多取一条，用来判断有没有下一页。
     *
     * @param pageSize 本页条数
     * @return 查询条数
     */
    public static int fetchSize(int pageSize) {
        // 多取一条只用来判断还有没有下一页。
        return pageSize + 1;
    }

    /**
     * 解码游标。空表示首页。坏游标仍是 40000。
     *
     * @param cursor 客户端游标
     * @return 时间和主键。首页为空
     */
    public static CursorCodec.Cursor decode(String cursor) {
        // 坏游标仍是 40000，这里不吞掉。
        return CursorCodec.decode(cursor);
    }

    /**
     * 游标里的时间。首页为空。
     *
     * @param cursor 已解码的游标
     * @return 业务时间。首页为空
     */
    public static LocalDateTime time(CursorCodec.Cursor cursor) {
        return cursor == null ? null : cursor.time();
    }

    /**
     * 游标里的主键。首页为空。
     *
     * @param cursor 已解码的游标
     * @return 主键。首页为空
     */
    public static Long id(CursorCodec.Cursor cursor) {
        return cursor == null ? null : cursor.id();
    }

    /**
     * 本页最后一条。空页没有游标可用。
     *
     * @param rows 本页
     * @return 最后一条。空页为空
     */
    public static <T> T last(List<T> rows) {
        // 空页没有最后一条，不能拿来拼下一页游标。
        if (rows == null || rows.isEmpty()) {
            return null;
        }
        return rows.get(rows.size() - 1);
    }

    /**
     * 去掉多取的那一条。名单只组装本页。
     *
     * @param rows     含多取的那一条
     * @param pageSize 客户端要的条数
     * @return 本页
     */
    public static <T> List<T> pageRows(List<T> rows, int pageSize) {
        // 没有多取的那条，这份名单就是本页。
        if (rows.size() <= pageSize) {
            return rows;
        }
        // 多取的那条不能出现在返回名单里。
        return List.copyOf(rows.subList(0, pageSize));
    }

    /**
     * 有多取的那一条时，用本页最后一条的时间和主键做下一页游标。
     *
     * @param rowCount 含多取的那一条的条数
     * @param pageSize 客户端要的条数
     * @param created  本页最后一条时间
     * @param id       本页最后一条主键
     * @return 下一页游标。没有下一页时为空
     */
    public static String nextCursor(int rowCount, int pageSize, LocalDateTime created, Long id) {
        // 条数没超出，或最后一条缺时间、主键，就没有下一页。
        if (rowCount <= pageSize || created == null || id == null) {
            return null;
        }
        return CursorCodec.encode(created, id);
    }

    /**
     * 去掉多取的那一条后组成本页。
     *
     * @param rowCount 含多取的那一条的条数
     * @param pageSize 客户端要的条数
     * @param created  本页最后一条时间
     * @param id       本页最后一条主键
     * @param items    已按本页组装的结果
     * @return 一页
     */
    public static <T> PageResult<T> page(int rowCount, int pageSize, LocalDateTime created, Long id, List<T> items) {
        // 游标仍看含多取的条数，items 已经是本页。
        return new PageResult<>(items, nextCursor(rowCount, pageSize, created, id));
    }

    /**
     * 用本页最后一条的时间和主键组成本页。空页没有下一页游标。
     *
     * @param rowCount 含多取的那一条的条数
     * @param pageSize 客户端要的条数
     * @param pageRows 已裁成的本页
     * @param created  本页最后一条时间
     * @param id       本页最后一条主键
     * @param items    已按本页组装的结果
     * @return 一页
     */
    public static <T, R> PageResult<R> page(int rowCount, int pageSize, List<T> pageRows,
            Function<T, LocalDateTime> created, Function<T, Long> id, List<R> items) {
        // 游标取裁过的本页最后一条，不要用多取的那一条。
        T last = last(pageRows);
        return page(rowCount, pageSize,
                last == null ? null : created.apply(last),
                last == null ? null : id.apply(last),
                items);
    }
}
