package com.example.util;

import javax.servlet.http.HttpServletRequest;

/**
 * 客户端真实 IP 取值
 * 反向代理/网关场景下，容器看到的 remoteAddr 是代理地址，真实客户端 IP 通常在
 * X-Forwarded-For（多级代理时逗号分隔）/ X-Real-IP / Proxy-Client-IP 等请求头中。
 * 取值顺序：X-Forwarded-For 第一个有效地址 -> X-Real-IP -> Proxy-Client-IP -> remoteAddr。
 *
 * 注意：这些请求头可被客户端伪造，只有在本应用前面存在“会覆盖该头”的可信代理时才有意义；
 * 直接暴露公网时记录值仅作参考。
 */
public final class ClientIpUtil {

    private static final String[] HEADERS = {
            "X-Forwarded-For", "X-Real-IP", "Proxy-Client-IP", "WL-Proxy-Client-IP"
    };

    private ClientIpUtil() { }

    public static String getClientIp(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }
        for (String header : HEADERS) {
            String value = request.getHeader(header);
            if (!isValid(value)) {
                continue;
            }
            if ("X-Forwarded-For".equals(header)) {
                for (String part : value.split(",")) {
                    if (isValid(part)) {
                        return truncate(part.trim());
                    }
                }
            } else {
                return truncate(value.trim());
            }
        }
        String remote = request.getRemoteAddr();
        return isValid(remote) ? truncate(remote) : "unknown";
    }

    private static boolean isValid(String value) {
        return value != null && !value.trim().isEmpty() && !"unknown".equalsIgnoreCase(value.trim());
    }

    /** 日志表 ip 列为 VARCHAR(30)，超长截断 */
    private static String truncate(String ip) {
        return ip.length() > 30 ? ip.substring(0, 30) : ip;
    }
}
