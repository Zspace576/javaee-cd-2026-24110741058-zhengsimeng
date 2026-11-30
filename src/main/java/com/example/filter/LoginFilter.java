package com.example.filter;

import com.example.entity.Member;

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

/**
 * 登录过滤器
 * 白名单（无需登录）：首页、登录/注册、菜单浏览、静态资源
 * 需要登录：购物车、订单、积分、管理端
 * 管理端（/admin）仅管理员角色可访问
 */
public class LoginFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getRequestURI().substring(req.getContextPath().length());
        if (path.isEmpty()) {
            path = "/";
        }

        // 1. 公开路径直接放行
        if (isPublic(path)) {
            chain.doFilter(request, response);
            return;
        }

        // 2. 未登录 -> 跳登录页
        HttpSession session = req.getSession();
        Member member = (Member) session.getAttribute("member");
        if (member == null) {
            resp.sendRedirect(req.getContextPath() + "/loginPage.action");
            return;
        }

        // 3. 管理端仅管理员可进
        if (path.startsWith("/admin") && !"admin".equals(member.getRole())) {
            resp.sendRedirect(req.getContextPath() + "/index.jsp");
            return;
        }

        chain.doFilter(request, response);
    }

    /** 公开路径判断 */
    private boolean isPublic(String path) {
        return path.equals("/")
                || path.startsWith("/index.jsp")
                || path.startsWith("/login")
                || path.startsWith("/register")
                || path.startsWith("/menu")
                || path.startsWith("/drink")
                || path.startsWith("/img")
                || path.startsWith("/health");
    }

    @Override
    public void init(FilterConfig filterConfig) { }

    @Override
    public void destroy() { }
}
