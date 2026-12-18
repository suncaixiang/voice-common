package com.voice.infrastructure.web;

import org.slf4j.MDC;

/**
 * 当前请求的编号。放在响应头和日志 MDC 里。
 *
 * @author scx
 */
public final class RequestIds {
    public static final String HEADER = "X-Request-Id";
    public static final String MDC_KEY = "requestId";

    private RequestIds() {
    }

    public static String current() {
        String id = MDC.get(MDC_KEY);
        return id == null ? "" : id;
    }
}
