package com.voice.common.api;

import java.util.List;

/**
 * 按游标返回的一页数据。
 *
 * @param items 当前页数据
 * @param nextCursor 下一页游标。没有下一页时为空
 * @author scx
 */
public record PageResult<T>(
        /** 当前页数据。 */
        List<T> items,
        /** 下一页游标。没有下一页时为空。 */
        String nextCursor) {
}
