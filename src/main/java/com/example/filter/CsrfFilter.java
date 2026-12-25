package com.example.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * CSRF 防护过滤器
 * 1. 为每个会话生成随机令牌，页面表单通过隐藏域 _csrf 回传；
 * 2. 所有 POST 请求必须携带与 Session 一致的令牌，否则返回 403 并提示；
 * 3. 令牌用 SecureRandom 生成，比较时使用常量时间比较，避免时序侧信道。
 */
public class CsrfFilter implements Filter {

    private static final String TOKEN_ATTR = "csrfToken";
    private static final String TOKEN_PARAM = "_csrf";
    private static final SecureRandom RANDOM = new SecureRandom();

    /** 写操作路径（去掉 .action 后缀）：只允许 POST，GET 一律拒绝 */
    private static final Set<String> POST_ONLY = new HashSet<>(Arrays.asList(
            "/cart_add", "/cart_remove", "/cart_clear", "/order_submit",
            "/admin/drink_add", "/admin/drink_update", "/admin/drink_toggle",
            "/admin/category_add", "/admin/order_next", "/admin/stock_update",
            "/admin/member_toggle", "/admin/group_deal_add"));

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getRequestURI().substring(req.getContextPath().length());
        if (isStatic(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession();
        String token = (String) session.getAttribute(TOKEN_ATTR);
        if (token == null) {
            token = newToken();
            session.setAttribute(TOKEN_ATTR, token);
        }

        if (POST_ONLY.contains(normalize(path)) && !"POST".equalsIgnoreCase(req.getMethod())) {
            reject(req, resp, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                    "该操作属于写操作，必须使用 POST 提交，请返回页面通过表单操作。");
            return;
        }

        if ("POST".equalsIgnoreCase(req.getMethod())) {
            // 先固定编码，避免后续 Struts 读取中文参数时乱码
            req.setCharacterEncoding("UTF-8");
            String submitted = req.getParameter(TOKEN_PARAM);
            if (!matches(token, submitted)) {
                reject(req, resp, HttpServletResponse.SC_FORBIDDEN,
                        "CSRF 校验失败：表单令牌缺失或已失效，请返回页面刷新后重新提交。");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    /** 静态资源不参与令牌校验，也不创建会话 */
    private boolean isStatic(String path) {
        return path.startsWith("/img/")
                || path.endsWith(".css") || path.endsWith(".js")
                || path.endsWith(".jpg") || path.endsWith(".png")
                || path.endsWith(".gif") || path.endsWith(".ico")
                || path.startsWith("/health");
    }

    /** 归一化请求路径：去掉 ;jsessionid=... 与 .action 后缀 */
    private String normalize(String path) {
        int idx = path.indexOf(';');
        if (idx >= 0) {
            path = path.substring(0, idx);
        }
        if (path.endsWith(".action")) {
            path = path.substring(0, path.length() - ".action".length());
        }
        return path;
    }

    private String newToken() {        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        StringBuilder sb = new StringBuilder(64);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private boolean matches(String expected, String actual) {
        if (expected == null || actual == null) {
            return false;
        }
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                actual.getBytes(StandardCharsets.UTF_8));
    }

    private void reject(HttpServletRequest req, HttpServletResponse resp, int status, String message)
            throws IOException {
        resp.setStatus(status);
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");
        resp.getWriter().write("<!DOCTYPE html><html lang=\"zh-CN\"><head><meta charset=\"UTF-8\">"
                + "<title>请求被拒绝</title></head>"
                + "<body style=\"font-family:'Microsoft YaHei',sans-serif;padding:48px;background:#fdf6f0;\">"
                + "<h2 style=\"color:#e74c3c;\">请求被拒绝</h2>"
                + "<p style=\"color:#5a3b1e;\">" + message + "</p>"
                + "<p><a href=\"" + req.getContextPath() + "/index.jsp\">返回首页</a></p>"
                + "</body></html>");
    }

    @Override
    public void init(FilterConfig filterConfig) { }

    @Override
    public void destroy() { }
}
