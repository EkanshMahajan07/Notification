package com.notification.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;

@Component
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtProvider jwtProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String requestURL = request.getRequestURL().toString();
        String requestURI = request.getRequestURI();
        log.info("Processing request: {} {}", request.getMethod(), requestURL);

        // Skip JWT processing for public endpoints
        if (isPublicEndpoint(requestURI)) {
            log.info("Skipping JWT validation for public endpoint: {}", requestURI);
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String bearerToken = request.getHeader("Authorization");
            log.info("Authorization header: {}", bearerToken != null ? "Present" : "Missing");
            
            if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
                String token = jwtProvider.getTokenFromHeader(bearerToken);
                log.info("Extracted token length: {}", token != null ? token.length() : 0);
                
                if (token != null && jwtProvider.validateToken(token)) {
                    String userId = jwtProvider.getUserIdFromToken(token);
                    String email = jwtProvider.getEmailFromToken(token);
                    
                    UsernamePasswordAuthenticationToken authentication = 
                            new UsernamePasswordAuthenticationToken(
                                    userId, 
                                    null, 
                                    new ArrayList<>()
                            );
                    authentication.setDetails("{\"email\": \"" + email + "\"}");
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    log.info("JWT token validated successfully for user: {} with email: {}", userId, email);
                } else {
                    log.warn("Invalid JWT token");
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                }
            } else {
                log.warn("No Bearer token found in Authorization header for protected endpoint: {}", requestURL);
                if (!requestURL.contains("/api/public/") && !requestURL.contains("/api/auth/") 
                    && !requestURL.contains("/actuator/")) {
                    log.warn("Request to protected endpoint without proper authorization: {}", requestURL);
                }
            }
        } catch (Exception e) {
            log.error("JWT token validation error for URL: {}", requestURL, e);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Check if the endpoint is public and should skip JWT validation
     */
    private boolean isPublicEndpoint(String requestURI) {
        return requestURI.startsWith("/api/notifications/public/") ||
               requestURI.startsWith("/api/notifications/test-no-auth") ||
               requestURI.startsWith("/api/notifications/generate-test-jwt") ||
               requestURI.startsWith("/api/test/notifications/") ||
               requestURI.startsWith("/api/admin/email/") ||
               requestURI.startsWith("/api/simple/notifications/") ||
               requestURI.startsWith("/actuator/health") ||
               requestURI.startsWith("/h2-console/");
    }
}
