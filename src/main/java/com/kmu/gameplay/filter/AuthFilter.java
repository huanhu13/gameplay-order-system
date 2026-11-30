package com.kmu.gameplay.filter;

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
 * 登录检查过滤器。
 * 拦截路径：/playmates、/playmate/*（在 web.xml 中配置）。
 * 放行规则：/login、/logout、静态资源不拦截；其余请求必须 session 里有 loginUser，
 *          否则 302 到登录页，并带上原始目标地址方便登录后跳回。
 * 顺序：EncodingFilter → AuthFilter → Servlet。
 */
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String uri = req.getRequestURI();
        // 放行规则：登录页、注销、静态资源
        boolean white = uri.endsWith("/login") || uri.endsWith("/logout")
                || uri.contains("/css/") || uri.contains("/js/") || uri.contains("/images/");
        if (white) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        boolean logged = session != null && session.getAttribute("loginUser") != null;
        if (logged) {
            chain.doFilter(request, response);
        } else {
            String target = uri.substring(req.getContextPath().length());
            resp.sendRedirect(req.getContextPath() + "/login?from=" + target);
        }
    }

    @Override
    public void destroy() {
    }
}
