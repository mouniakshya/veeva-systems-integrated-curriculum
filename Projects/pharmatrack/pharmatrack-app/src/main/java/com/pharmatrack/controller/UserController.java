package com.pharmatrack.controller;

import com.pharmatrack.dto.UserRequest;
import com.pharmatrack.model.Role;
import com.pharmatrack.model.User;
import com.pharmatrack.service.AuthService;
import com.pharmatrack.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final AuthService authService;

    public UserController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @GetMapping
    public List<User> list(HttpServletRequest request) {
        authService.requireRole(request, Role.ADMIN);
        return userService.findAll();
    }

    @PostMapping
    public ResponseEntity<User> create(@Valid @RequestBody UserRequest req, HttpServletRequest request) {
        User admin = authService.requireRole(request, Role.ADMIN);
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.create(req, admin));
    }

    @PutMapping("/{id}/toggle-active")
    public User toggleActive(@PathVariable Long id, HttpServletRequest request) {
        User admin = authService.requireRole(request, Role.ADMIN);
        return userService.toggleActive(id, admin);
    }
}
