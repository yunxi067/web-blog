package com.itzhihao.demo.filter;

import java.io.IOException;
import java.util.Set;

import com.itzhihao.demo.model.User;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class AuthFilter implements Filter {

    private static final Set<String> PUBLIC_PATHS = Set.of(
            "/",
            "/index.jsp",
            "/user/login",
            "/user/register"
    );

    private static final String[] ADMIN_PATH_PREFIXES = {
            "/admin",
            "/space/admin",
            "/manage/admin"
    };

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String contextPath = httpRequest.getContextPath();
        String uri = httpRequest.getRequestURI();
        String path = uri.substring(contextPath.length());

        if (isPublicPath(path) || isStaticAsset(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = httpRequest.getSession(false);
        User loginUser = session == null ? null : (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            httpResponse.sendRedirect(contextPath + "/user/login");
            return;
        }

        if (requiresAdmin(path) && (loginUser.getRole() == null || !"ADMIN".equals(loginUser.getRole()))) {
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "仅管理员可访问该页面");
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean isPublicPath(String path) {
        if (PUBLIC_PATHS.contains(path)) {
            return true;
        }
        return path.startsWith("/user/login")
                || path.startsWith("/user/register")
                || path.startsWith("/hot")
                || path.startsWith("/explore")
                || path.startsWith("/files/raw")
                || path.startsWith("/files/preview")
                || path.startsWith("/notifications/api"); // 通知API允许匿名访问（内部会检查登录状态）
    }

    private boolean requiresAdmin(String path) {
        for (String prefix : ADMIN_PATH_PREFIXES) {
            if (path.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    private boolean isStaticAsset(String path) {
        return path.startsWith("/resources")
                || path.startsWith("/assets")
                || path.endsWith(".css")
                || path.endsWith(".js")
                || path.endsWith(".png")
                || path.endsWith(".jpg")
                || path.endsWith(".svg")
                || path.endsWith(".ico");
    }
}


