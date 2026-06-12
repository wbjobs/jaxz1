package com.innovativeintelli.authandautherization.util;

import javax.servlet.http.HttpServletRequest;

public final class IpAddressUtil {

    private static final String UNKNOWN = "unknown";
    private static final String[] HEADER_NAMES = {
            "X-Forwarded-For",
            "X-Real-IP",
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP",
            "HTTP_X_FORWARDED_FOR"
    };

    private IpAddressUtil() {
    }

    public static String getClientIp(HttpServletRequest request) {
        if (request == null) {
            return "";
        }
        String ip = null;
        for (String headerName : HEADER_NAMES) {
            ip = request.getHeader(headerName);
            if (ip != null && !ip.isEmpty() && !UNKNOWN.equalsIgnoreCase(ip)) {
                break;
            }
            ip = null;
        }
        if (ip == null) {
            ip = request.getRemoteAddr();
        }
        if (ip == null) {
            return "";
        }
        // X-Forwarded-For may contain multiple IPs: client, proxy1, proxy2
        int commaIndex = ip.indexOf(',');
        if (commaIndex > 0) {
            ip = ip.substring(0, commaIndex).trim();
        }
        return ip;
    }
}
