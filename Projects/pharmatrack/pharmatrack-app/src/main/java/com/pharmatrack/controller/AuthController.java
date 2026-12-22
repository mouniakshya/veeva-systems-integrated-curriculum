package com.pharmatrack.controller;

import com.pharmatrack.dto.LoginRequest;
import com.pharmatrack.model.User;
import com.pharmatrack.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<User> login(@Valid @RequestBody LoginRequest req, HttpServletRequest request) {
        User user = authService.loginSession(request, req.getUsername(), req.getPassword());
        return ResponseEntity.ok(user);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpServletRequest request) {
        authService.logoutSession(request);
        return ResponseEntity.ok(Map.of("message", "Logged out"));
    }

    @GetMapping("/me")
    public ResponseEntity<User> me(HttpServletRequest request) {
        return ResponseEntity.ok(authService.resolveCurrentUser(request));
    }
}
