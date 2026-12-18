package com.voice.infrastructure.web;

import com.voice.infrastructure.config.VoiceProperties;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author scx
 */
class DocsGateFilterTest {
    @Test
    void productionHidesDocHtml() throws Exception {
        DocsGateFilter filter = filter(false);
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean called = new AtomicBoolean();
        filter.doFilter(new MockHttpServletRequest("GET", "/doc.html"), response, (request, resp) -> called.set(true));
        assertEquals(404, response.getStatus());
        assertFalse(called.get());
    }

    @Test
    void productionHidesDocHtmlBehindContextPath() throws Exception {
        DocsGateFilter filter = filter(false);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/app/doc.html");
        request.setContextPath("/app");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean called = new AtomicBoolean();
        filter.doFilter(request, response, (req, resp) -> called.set(true));
        assertEquals(404, response.getStatus());
        assertFalse(called.get());
    }

    @Test
    void localPassesDocHtml() throws Exception {
        DocsGateFilter filter = filter(true);
        AtomicBoolean called = new AtomicBoolean();
        filter.doFilter(new MockHttpServletRequest("GET", "/v3/api-docs"), new MockHttpServletResponse(),
                (request, response) -> called.set(true));
        assertTrue(called.get());
    }

    private static DocsGateFilter filter(boolean enabled) {
        VoiceProperties properties = new VoiceProperties();
        properties.getDocs().setEnabled(enabled);
        DocsGateFilter filter = new DocsGateFilter();
        ReflectionTestUtils.setField(filter, "properties", properties);
        return filter;
    }
}
