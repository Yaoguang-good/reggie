package com.example.demo.common;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/** 用户端 Session 校验：白名单外的请求必须有 user 会话。 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class LoginCheckFilter extends OncePerRequestFilter {

    private static final String[] WHITELIST = {
            "/", "/error", "/favicon.ico",
            "/front/**",
            // 用户端页面复用了 backend 目录下的 Vue/Element UI/axios 等公共静态资源
            "/backend/**",
            "/common/**",
            "/user/sendMsg", "/user/login", "/user/loginout"
    };

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String uri = request.getRequestURI();
        if ("OPTIONS".equalsIgnoreCase(request.getMethod()) || isWhiteListed(uri)) {
            filterChain.doFilter(request, response);
            return;
        }

        HttpSession session = request.getSession(false);
        Long userId = session == null ? null : (Long) session.getAttribute("user");
        if (userId == null) {
            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":0,\"msg\":\"NOTLOGIN\",\"data\":null,\"map\":{}}");
            return;
        }

        BaseContext.setCurrentId(userId);
        try {
            filterChain.doFilter(request, response);
        } finally {
            BaseContext.removeCurrentId();
        }
    }

    private boolean isWhiteListed(String uri) {
        for (String pattern : WHITELIST) {
            if (pathMatcher.match(pattern, uri)) {
                return true;
            }
        }
        return false;
    }
}
