package com.blog.interceptor;

import com.blog.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loginUser") == null) {
            response.sendRedirect("/login");
            return false;
        }
        User user = (User) session.getAttribute("loginUser");
        if (user.getRoleId() != null && user.getRoleId() == 3) {
            session.setAttribute("authError", "您没有访问管理后台的权限");
            response.sendRedirect("/");
            return false;
        }
        return true;
    }

    /** Check if current user is admin (role_id <= 2) */
    public static boolean isAdmin(HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        return user != null && user.getRoleId() != null && user.getRoleId() <= 2;
    }

    /** Check if current user is super admin (role_id == 1) */
    public static boolean isSuperAdmin(HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        return user != null && user.getRoleId() != null && user.getRoleId() == 1;
    }

    /** Get current user id from session */
    public static Long getUserId(HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        return user != null ? user.getId() : null;
    }
}
