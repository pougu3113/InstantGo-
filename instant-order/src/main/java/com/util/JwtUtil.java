package com.util;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

public final class JwtUtil {

    private JwtUtil() {
    }

    public static Long getCurrentUserId() {
        String subject = getCurrentJwt().getSubject();
        try {
            return Long.valueOf(subject);
        } catch (NumberFormatException ex) {
            throw new BadCredentialsException("JWT subject must contain a valid user ID", ex);
        }
    }

    public static String getCurrentUserRole() {
        Object claim = getCurrentJwt().getClaims().get("role");
        if (!(claim instanceof String role) || role.isBlank()) {
            throw new BadCredentialsException("JWT must contain a valid role");
        }
        return role;
    }

    private static Jwt getCurrentJwt() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuthentication
                && jwtAuthentication.isAuthenticated()) {
            return jwtAuthentication.getToken();
        }
        throw new AuthenticationCredentialsNotFoundException("No authenticated JWT in the current context");
    }
}
