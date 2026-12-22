package com.pharmatrack.service;

import com.pharmatrack.exception.ForbiddenException;
import com.pharmatrack.exception.UnauthorizedException;
import com.pharmatrack.model.Role;
import com.pharmatrack.model.User;
import com.pharmatrack.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;

@Service
public class AuthService {

    public static final String SESSION_USER_KEY = "PHARMATRACK_USER";

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User authenticate(String username, String password) {
        User user = userRepository.findByUsernameIgnoreCase(username.trim())
                .orElseThrow(() -> new UnauthorizedException("Invalid username or password"));
        if (!user.isActive()) {
            throw new UnauthorizedException("User account is disabled");
        }
        if (!PasswordUtil.matches(password, user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid username or password");
        }
        return user;
    }

    public User loginSession(HttpServletRequest request, String username, String password) {
        User user = authenticate(username, password);
        HttpSession session = request.getSession(true);
        session.setAttribute(SESSION_USER_KEY, user.getUsername());
        return user;
    }

    public void logoutSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    public User resolveCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object usernameObj = session.getAttribute(SESSION_USER_KEY);
            if (usernameObj instanceof String username) {
                return userRepository.findByUsernameIgnoreCase(username)
                        .filter(User::isActive)
                        .orElseThrow(() -> new UnauthorizedException("Session is no longer valid"));
            }
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Basic ")) {
            String decoded = new String(
                    Base64.getDecoder().decode(authHeader.substring(6).trim()),
                    StandardCharsets.UTF_8);
            int idx = decoded.indexOf(':');
            if (idx > 0) {
                String username = decoded.substring(0, idx);
                String password = decoded.substring(idx + 1);
                return authenticate(username, password);
            }
        }

        throw new UnauthorizedException("Authentication required");
    }

    public User requireRole(HttpServletRequest request, Role... allowedRoles) {
        User user = resolveCurrentUser(request);
        boolean permitted = Arrays.stream(allowedRoles).anyMatch(r -> r == user.getRole());
        if (!permitted) {
            throw new ForbiddenException("Access denied for role: " + user.getRole());
        }
        return user;
    }
}
