package com.voice.infrastructure.web;

import com.voice.infrastructure.config.VoiceProperties;
import jakarta.annotation.Resource;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 生产环境不暴露 Knife4j 和 OpenAPI。
 *
 * @author scx
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class DocsGateFilter extends OncePerRequestFilter {
    private static final String[] PREFIXES = {
            "/doc.html",
            "/v3/api-docs",
            "/swagger-ui",
            "/swagger-resources",
            "/webjars/"
    };

    @Resource
    private VoiceProperties properties;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        // 文档关闭时这些路径按不存在，生产不暴露 Knife4j。
        if (!properties.getDocs().isEnabled() && isDoc(applicationPath(request))) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        filterChain.doFilter(request, response);
    }

    static String applicationPath(HttpServletRequest request) {
        String uri = request.getRequestURI();
        // 没有 URI 时不当文档路径。
        if (uri == null) {
            return "";
        }
        String contextPath = request.getContextPath();
        // 文档前缀不含 /app、/admin 上下文。
        if (contextPath != null && !contextPath.isEmpty()
                && (uri.equals(contextPath) || uri.startsWith(contextPath + "/"))) {
            uri = uri.substring(contextPath.length());
        }
        // 去掉上下文后为空，按根路径比较。
        return uri.isEmpty() ? "/" : uri;
    }

    public static boolean isDoc(String uri) {
        // 空路径不是文档。
        if (uri == null) {
            return false;
        }
        for (String prefix : PREFIXES) {
            // 前缀也算，/webjars/ 后面还有静态资源。
            if (uri.equals(prefix) || uri.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }
}
