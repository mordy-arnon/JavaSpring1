package org.kahoot.builder.util;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AuthUtil {
    
    @Autowired
    private JwtUtil jwtUtil;
    
    public Long getCurrentUserId(HttpServletRequest request) {
        String token = extractTokenFromRequest(request);
        if (token == null || !jwtUtil.isTokenValid(token)) {
            throw new RuntimeException("Invalid or missing token");
        }
        return jwtUtil.extractUserId(token);
    }
    
    public String getCurrentUsername(HttpServletRequest request) {
        String token = extractTokenFromRequest(request);
        if (token == null || !jwtUtil.isTokenValid(token)) {
            throw new RuntimeException("Invalid or missing token");
        }
        return jwtUtil.extractUsername(token);
    }
    
    public boolean isAuthenticated(HttpServletRequest request) {
        String token = extractTokenFromRequest(request);
        return token != null && jwtUtil.isTokenValid(token);
    }
    
    private String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7); // Remove "Bearer " prefix
        }
        return null;
    }
} 