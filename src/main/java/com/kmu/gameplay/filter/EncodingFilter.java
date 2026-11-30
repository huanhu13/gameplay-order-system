package com.kmu.gameplay.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import java.io.IOException;

/**
 * 统一编码过滤器：拦截所有请求，在参数解析之前把编码设为 UTF-8。
 * 作用：把实验二里每个 Servlet 都要写的 setCharacterEncoding 收敛成一处。
 * 顺序：在 web.xml 中排在 AuthFilter 之前。
 */
public class EncodingFilter implements Filter {

    private String encoding = "UTF-8";

    @Override
    public void init(FilterConfig config) {
        String v = config.getInitParameter("encoding");
        if (v != null && !v.trim().isEmpty()) {
            encoding = v;
        }
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        request.setCharacterEncoding(encoding);
        response.setCharacterEncoding(encoding);
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
