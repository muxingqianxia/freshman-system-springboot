package com.freshman.common;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        HttpSession session = request.getSession();
        Object userId = session.getAttribute("userId");

        if (userId == null) {
            response.sendRedirect("/login");
            return false;
        }

        // 检查 admin 路径的权限
        String path = request.getRequestURI();
        if (path.startsWith("/admin") && !"admin".equals(session.getAttribute("role"))) {
            response.sendRedirect("/user/dashboard");
            return false;
        }

        return true;
    }
}
