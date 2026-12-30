package com.gdlr.common.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;

public final class ClientIpUtils {
    private static final String UNKNOWN = "unknow";
    private static final int MAX_LEN = 64;
    private ClientIpUtils() {}

    public static String resolve(HttpServletRequest request) {
        // X-Real-IP 由自己的 Nginx 覆盖写入，最可信；XFF 只作兜底
        String ip = firstText(request.getHeader("X-Real-IP"), request.getHeader("X-Forwarded-For"));
        if (ip != null) {
            int comma = ip.indexOf(',');          // 多级代理形如 "client, proxy1, proxy2"
            if (comma > 0) ip = ip.substring(0, comma);
            ip = ip.trim();
            if (!ip.isEmpty() && !UNKNOWN.equalsIgnoreCase(ip)) return normalize(ip);
        }
        return normalize(request.getRemoteAddr());
    }

    private static String firstText(String a, String b) {
        if (StringUtils.hasText(a) && !UNKNOWN.equalsIgnoreCase(a)) return a;
        if (StringUtils.hasText(b) && !UNKNOWN.equalsIgnoreCase(b)) return b;
        return null;
    }

    /** ::1 / 0:0:0:0:0:0:0:1 归一成 127.0.0.1，去掉 IPv6 方括号和 ::ffff: 映射前缀 */
    private static String normalize(String ip) {
        if (ip == null) return "";
        if (ip.startsWith("[")) {
            int end = ip.indexOf(']');
            if (end > 0) ip = ip.substring(1, end);
        }
        if ("::1".equals(ip) || "0:0:0:0:0:0:0:1".equals(ip)) return "127.0.0.1";
        if (ip.startsWith("::ffff:")) return ip.substring(7);
        return ip.length() > MAX_LEN ? ip.substring(0, MAX_LEN) : ip;  // 防超长头写库报错
    }
}
