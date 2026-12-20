package com.voice.infrastructure.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.voice.common.error.ErrorCode;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * 验证上传限流在读取表单前生效，异常断开不泄漏许可。
 *
 * @author scx
 */
class UploadConcurrencyFilterTest {
    /** 未提供请求长度的上传同样受保护。 */
    private static MockHttpServletRequest upload() {
        var request = new MockHttpServletRequest("POST", "/media/images/upload");
        request.setContentType("multipart/form-data; boundary=example");
        return request;
    }

    /** 占满许可时普通请求继续通过，上传断开后可再次使用。 */
    @Test
    void rejectsOnlyConcurrentUploads() throws Exception {
        var json = new ObjectMapper();
        var filter = new UploadConcurrencyFilter(1, json);
        var busy = new MockHttpServletResponse();
        var ok = new MockHttpServletResponse();
        assertThrows(IOException.class, () -> filter.doFilter(upload(), ok, (req, res) -> {
            filter.doFilter(upload(), busy, (request, response) -> fail("超限请求不应进入表单解析"));
            filter.doFilter(new MockHttpServletRequest(), ok, (request, response) -> ok.setStatus(202));
            throw new IOException("disconnect");
        }));
        assertEquals(ErrorCode.BUSY.code(), json.readTree(busy.getContentAsByteArray()).get("code").asInt());
        assertEquals(202, ok.getStatus());
        filter.doFilter(upload(), ok, (request, response) -> ok.setStatus(201));
        assertEquals(201, ok.getStatus());
        assertEquals(ErrorCode.BAD_REQUEST.httpStatus(), new GlobalExceptionHandler().tooLarge().getStatusCode());
    }
}
