package com.voice.infrastructure.web;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 取注册用的客户端 IP。信任转发头时，用代理链最左侧的地址。
 *
 * @author scx
 */
public final class ClientAddresses {
    private ClientAddresses() {
    }

    public static String clientIp(HttpServletRequest request, boolean trustForwarded) {
        // 不信任转发头时只用连接地址，避免客户端伪造。
        if (trustForwarded) {
            String forwarded = first(request.getHeader("X-Forwarded-For"));
            // 代理链最左侧才是客户端。
            if (forwarded != null) {
                return forwarded;
            }
            String realIp = first(request.getHeader("X-Real-IP"));
            // 没有 X-Forwarded-For 时再看 X-Real-IP。
            if (realIp != null) {
                return realIp;
            }
        }
        return trim(request.getRemoteAddr());
    }

    private static String first(String header) {
        // 头是空的交给下一个来源，不把空白当 IP。
        if (header == null || header.isBlank()) {
            return null;
        }
        // 逗号后面是代理，只取最左侧。
        return trim(header.split(",")[0]);
    }

    private static String trim(String ip) {
        // 没有地址时用空串，注册计数不按 null。
        if (ip == null) {
            return "";
        }
        String value = ip.trim();
        // IPv6 字面量的方括号不入库。
        if (value.startsWith("[") && value.contains("]")) {
            value = value.substring(1, value.indexOf(']'));
        }
        int zone = value.indexOf('%');
        // 去掉 zone id，同一地址才能对上。
        if (zone > 0) {
            value = value.substring(0, zone);
        }
        // 入库列是 VARCHAR(45)，更长写不进去。
        return value.length() > 45 ? value.substring(0, 45) : value;
    }
}
