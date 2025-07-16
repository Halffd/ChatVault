package com.half.chatvault.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Enumeration;

/**
 * JWT authentication filter that processes the Authorization header and sets up the security context.
 */
@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String TOKEN_HEADER = "Authorization";
    private static final String TOKEN_PREFIX = "Bearer ";
    private static final String AUTH_HEADER = "X-Auth-Token";
    
    private final JwtTokenProvider tokenProvider;

    public JwtAuthenticationFilter(JwtTokenProvider tokenProvider) {
        this.tokenProvider = tokenProvider;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        if (request.getRequestURI().startsWith("/api/auth/")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        try {
            // Log request details for debugging
            logRequestDetails(request);
            
            // Get JWT token from request
            String jwt = getJwtFromRequest(request);
            
            if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) {
                // Get authentication from token and set it in the security context
                var authentication = tokenProvider.getAuthentication(jwt);
                
                // Set authentication details
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                
                // Set the authentication in the security context
                SecurityContextHolder.getContext().setAuthentication(authentication);
                
                log.debug("Authenticated user: {}", authentication.getName());
            } else if (requiresAuthentication(request)) {
                log.warn("No valid JWT token found for URL: {}", request.getRequestURI());
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized: Invalid or missing token");
                return;
            }
        } catch (ExpiredJwtException ex) {
            log.warn("Expired JWT token: {}", ex.getMessage());
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token has expired");
            return;
        } catch (Exception ex) {
            log.error("Failed to set user authentication in security context: {}", ex.getMessage(), ex);
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid authentication");
            return;
        }

        // Continue with the filter chain
        filterChain.doFilter(request, response);
    }
    
    /**
     * Log request details for debugging purposes
     */
    private void logRequestDetails(HttpServletRequest request) {
        if (log.isDebugEnabled()) {
            log.debug("Request URL: {} {}", request.getMethod(), request.getRequestURL());
            log.debug("Content Type: {}", request.getContentType());
            
            // Log headers
            Enumeration<String> headerNames = request.getHeaderNames();
            while (headerNames.hasMoreElements()) {
                String headerName = headerNames.nextElement();
                if (headerName.equalsIgnoreCase("authorization") || headerName.equalsIgnoreCase("x-auth-token")) {
                    log.debug("Header: {} = [REDACTED]", headerName);
                } else {
                    log.debug("Header: {} = {}", headerName, request.getHeader(headerName));
                }
            }
        }
    }
    
    /**
     * Check if the request requires authentication
     */
    private boolean requiresAuthentication(HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        
        // Public endpoints that don't require authentication
        if (requestURI.startsWith("/api/auth/") || 
            requestURI.startsWith("/v3/api-docs") || 
            requestURI.startsWith("/swagger-ui") ||
            requestURI.startsWith("/webjars/") ||
            requestURI.startsWith("/actuator/health")) {
            return false;
        }
        
        return true;
    }

    /**
     * Extract JWT token from the request
     */
    private String getJwtFromRequest(HttpServletRequest request) {
        // 1. Check Authorization header (Bearer token)
        String bearerToken = request.getHeader(TOKEN_HEADER);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(TOKEN_PREFIX)) {
            return bearerToken.substring(TOKEN_PREFIX.length());
        }
        
        // 2. Check custom auth header (X-Auth-Token)
        String authToken = request.getHeader(AUTH_HEADER);
        if (StringUtils.hasText(authToken)) {
            return authToken;
        }
        
        // 3. Check URL parameter (for WebSocket/SockJS fallback)
        String token = request.getParameter("token");
        if (StringUtils.hasText(token)) {
            return token;
        }
        
        return null;
    }
}
