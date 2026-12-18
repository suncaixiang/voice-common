package com.voice.common.api;

import java.util.List;

/**
 * 按页码返回的一页数据。
 *
 * @param items 当前页数据
 * @param total 总条数
 * @param page 页码，从 1 开始
 * @param size 每页条数
 * @author scx
 */
public record OffsetPage<T>(
        /** 当前页数据。 */
        List<T> items,
        /** 总条数。 */
        long total,
        /** 页码，从 1 开始。 */
        int page,
        /** 每页条数。 */
        int size) {
}
