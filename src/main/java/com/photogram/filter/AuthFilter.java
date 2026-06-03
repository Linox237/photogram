package com.photogram.filter;

import com.photogram.util.SessionUtil;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Set;

@WebFilter("/*")
public class AuthFilter implements Filter {

    private static final Set<String> PROTECTED_PREFIXES = Set.of(
            "/feed", "/post/new", "/post/edit", "/profile/edit");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String path = req.getServletPath();
        if (path == null || path.isEmpty()) {
            path = "/";
        }

        if (requiresAuth(path, req.getMethod()) && !SessionUtil.isLoggedIn(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean requiresAuth(String path, String method) {
        if (PROTECTED_PREFIXES.stream().anyMatch(path::startsWith)) {
            return true;
        }
        if (path.equals("/like") || path.equals("/comment") || path.equals("/follow")) {
            return "POST".equalsIgnoreCase(method);
        }
        if (path.equals("/post") && "POST".equalsIgnoreCase(method)) {
            return true;
        }
        return false;
    }
}
