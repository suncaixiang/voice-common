package com.voice.infrastructure.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Locale;

/**
 * JSON 和文本响应带上 UTF-8，避免浏览器按系统默认编码把中文显示成乱码。
 *
 * @author scx
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class Utf8CharsetFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        response.setCharacterEncoding("UTF-8");
        filterChain.doFilter(request, new Utf8Response(response));
    }

    /**
     * 写出 Content-Type 时补上 charset=UTF-8。
     *
     * @author scx
     */
    private static final class Utf8Response extends HttpServletResponseWrapper {
        private Utf8Response(HttpServletResponse response) {
            super(response);
        }

        @Override
        public void setContentType(String type) {
            super.setContentType(withCharset(type));
        }

        @Override
        public void setHeader(String name, String value) {
            // 部分组件用 setHeader 写类型，不走 setContentType。
            if (isContentType(name)) {
                super.setHeader(name, withCharset(value));
                return;
            }
            super.setHeader(name, value);
        }

        @Override
        public void addHeader(String name, String value) {
            // addHeader 不会进 setHeader，Content-Type 要再判一次。
            if (isContentType(name)) {
                super.addHeader(name, withCharset(value));
                return;
            }
            super.addHeader(name, value);
        }

        private static boolean isContentType(String name) {
            return "Content-Type".equalsIgnoreCase(name);
        }

        private static String withCharset(String type) {
            // 类型为空或已经带 charset 就不动，避免写两遍。
            if (type == null || type.isBlank() || type.toLowerCase(Locale.ROOT).contains("charset=")) {
                return type;
            }
            String lower = type.toLowerCase(Locale.ROOT);
            // 只给 JSON 和文本补编码，二进制带 charset 会被部分客户端拒掉。
            if (lower.startsWith("application/json") || lower.contains("+json") || lower.startsWith("text/")) {
                return type + ";charset=UTF-8";
            }
            return type;
        }
    }
}
