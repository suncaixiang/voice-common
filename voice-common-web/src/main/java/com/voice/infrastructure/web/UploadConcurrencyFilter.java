package com.voice.infrastructure.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.voice.common.api.ApiResponse;
import com.voice.common.error.ErrorCode;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.Semaphore;

/**
 * 在身份过滤器之后、Servlet 解析上传表单之前限制本进程的并发上传。
 *
 * @author scx
 */
@Component
@ConditionalOnProperty("voice.upload.max-concurrent")
@Order(Ordered.HIGHEST_PRECEDENCE + 30)
public final class UploadConcurrencyFilter extends OncePerRequestFilter {
    /** 同时占用临时磁盘及对象存储连接的请求数。 */
    private final Semaphore permits;
    /** 沿用应用的统一错误响应格式。 */
    private final com.fasterxml.jackson.databind.ObjectWriter json;

    public UploadConcurrencyFilter(@Value("${voice.upload.max-concurrent}") int limit, ObjectMapper json) {
        if (limit < 1) {
            throw new IllegalArgumentException("voice.upload.max-concurrent 必须大于零");
        }
        permits = new Semaphore(limit);
        this.json = json.writer();
    }

    /** 只检查请求头，不读取参数或文件，分块上传也受限。 */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !org.springframework.util.StringUtils.startsWithIgnoreCase(request.getContentType(), "multipart/");
    }

    /** 使用非阻塞许可，避免上传排队占满处理普通请求的线程。 */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (!permits.tryAcquire()) {
            ErrorCode code = ErrorCode.BUSY;
            response.setStatus(code.httpStatus().value());
            response.setContentType("application/json;charset=UTF-8");
            json.writeValue(response.getWriter(), ApiResponse.fail(code.code(), code.message(), RequestIds.current()));
            return;
        }
        try {
            chain.doFilter(request, response);
        } finally {
            // 同步上传成功、容器解析失败和客户端断开均归还许可。
            permits.release();
        }
    }
}
