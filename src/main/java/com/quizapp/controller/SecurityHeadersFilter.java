package com.quizapp.controller;

import com.quizapp.util.RequestRateLimiter;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Adds baseline HTTP security headers (CSP, clickjacking, MIME sniffing, HSTS)
 * and enforces per-IP rate limiting against automated bot floods.
 */
@WebFilter("/*")
public class SecurityHeadersFilter implements Filter {

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "SAMEORIGIN");
        response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        response.setHeader("Permissions-Policy", "camera=(), microphone=(), geolocation=()");
        response.setHeader(
                "Content-Security-Policy",
                "default-src 'self'; " +
                        "script-src 'self' 'unsafe-inline'; " +
                        "style-src 'self' 'unsafe-inline'; " +
                        "img-src 'self' data:; " +
                        "font-src 'self' data:; " +
                        "form-action 'self'; " +
                        "frame-ancestors 'self'; " +
                        "base-uri 'self'; " +
                        "object-src 'none'"
        );

        String forwardedProto = request.getHeader("X-Forwarded-Proto");
        if (request.isSecure() || "https".equalsIgnoreCase(forwardedProto)) {
            response.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
        }

        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (path.startsWith("/admin/")) {
            response.setHeader("X-Robots-Tag", "noindex, nofollow");
        }

        boolean isStaticAsset = path.startsWith("/css/")
                || path.startsWith("/js/")
                || path.startsWith("/images/")
                || "/favicon.ico".equals(path);

        if (!isStaticAsset) {
            String clientIp = RequestRateLimiter.extractClientIp(request);
            if (!RequestRateLimiter.allowGeneralRequest(clientIp)) {
                response.setHeader("Retry-After", "60");
                response.sendError(429, "Too many requests. Please slow down.");
                return;
            }
        }

        chain.doFilter(request, response);
    }
}
