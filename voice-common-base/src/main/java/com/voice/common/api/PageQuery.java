package com.voice.common.api;

/**
 * 把页码和每页条数收成可用的值。空页码从 1 开始，空页大小用 20。
 *
 * @author scx
 */
public final class PageQuery {
    private PageQuery() {
    }

    public static int size(Integer size) {
        // 没传页大小时用 20。
        if (size == null) {
            return 20;
        }
        // 小于 1 仍给 1，避免偏移算出空页。
        if (size < 1) {
            return 1;
        }
        // 合法条数保持原值，不把调用方要的页截短。
        return size;
    }

    public static int page(Integer page) {
        // 空或小于 1 都从第一页起，0 不能当偏移。
        if (page == null || page < 1) {
            return 1;
        }
        return page;
    }
}
