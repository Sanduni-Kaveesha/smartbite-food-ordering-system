package com.smartbite.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collection;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final RequestCache requestCache = new HttpSessionRequestCache();

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

        // 1. Staff and Admin Roles route directly to their specific operational dashboards
        for (GrantedAuthority authority : authorities) {
            String role = authority.getAuthority();
            if (role.equals("ROLE_SYSTEM_ADMIN") || role.equals("SYSTEM_ADMIN")) {
                response.sendRedirect("/admin/dashboard");
                return;
            } else if (role.equals("ROLE_RESTAURANT_MANAGER")) {
                response.sendRedirect("/dashboard");
                return;
            } else if (role.equals("ROLE_KITCHEN_SUPERVISOR")) {
                response.sendRedirect("/kitchen");
                return;
            } else if (role.equals("ROLE_INVENTORY_MANAGER")) {
                response.sendRedirect("/inventory");
                return;
            } else if (role.equals("ROLE_DELIVERY_COORDINATOR")) {
                response.sendRedirect("/dispatch");
                return;
            } else if (role.equals("ROLE_RIDER")) {
                response.sendRedirect("/rider/dashboard");
                return;
            }
        }

        // 2. Customers and General Users:
        // If they were redirected to login from an interrupted action (e.g. checkout, cart, profile), resume there.
        SavedRequest savedRequest = requestCache.getRequest(request, response);
        if (savedRequest != null) {
            String targetUrl = savedRequest.getRedirectUrl();
            if (targetUrl != null 
                    && !targetUrl.contains("/login") 
                    && !targetUrl.contains("/signup")
                    && !targetUrl.contains("/error")
                    && (targetUrl.contains("/checkout") || targetUrl.contains("/orders") || targetUrl.contains("/profile") || targetUrl.contains("/cart"))) {
                response.sendRedirect(targetUrl);
                return;
            }
        }

        // Default redirect for customers is the customer menu
        response.sendRedirect("/menu");
    }
}
