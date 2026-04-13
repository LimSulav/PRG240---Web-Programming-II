package com.example.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Protects /employee/** UI pages.
 * Redirects unauthenticated users to /login.
 *
 * Excluded paths (configured in dispatcher-servlet.xml):
 *   /employee/register  -- public, no login required
 *   /employee/api/**    -- handled by JwtAuthInterceptor instead
 */
@Component
public class SessionAuthInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(SessionAuthInterceptor.class);

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        HttpSession session = request.getSession(false);

        if (session != null && session.getAttribute("loggedInUser") != null) {
            return true; // authenticated — let the request through
        }

        String uri = request.getRequestURI();
        logger.info("Unauthenticated access to {} — redirecting to login", uri);
        response.sendRedirect(request.getContextPath() + "/login");
        return false;
    }
}
