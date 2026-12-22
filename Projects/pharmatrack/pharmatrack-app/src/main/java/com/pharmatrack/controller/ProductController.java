package com.pharmatrack.controller;

import com.pharmatrack.dto.ProductRequest;
import com.pharmatrack.model.Product;
import com.pharmatrack.model.Role;
import com.pharmatrack.model.User;
import com.pharmatrack.service.AuthService;
import com.pharmatrack.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final AuthService authService;

    public ProductController(ProductService productService, AuthService authService) {
        this.productService = productService;
        this.authService = authService;
    }

    @GetMapping
    public List<Product> list(@RequestParam(required = false) String search, HttpServletRequest request) {
        authService.resolveCurrentUser(request);
        return productService.findAll(search);
    }

    @GetMapping("/{id}")
    public Product getById(@PathVariable Long id, HttpServletRequest request) {
        authService.resolveCurrentUser(request);
        return productService.findById(id);
    }

    @PostMapping
    public ResponseEntity<Product> create(@Valid @RequestBody ProductRequest req, HttpServletRequest request) {
        User admin = authService.requireRole(request, Role.ADMIN);
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.create(req, admin));
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @Valid @RequestBody ProductRequest req, HttpServletRequest request) {
        User admin = authService.requireRole(request, Role.ADMIN);
        return productService.update(id, req, admin);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id, HttpServletRequest request) {
        User admin = authService.requireRole(request, Role.ADMIN);
        productService.delete(id, admin);
        return ResponseEntity.ok(Map.of("message", "Medicine deleted successfully"));
    }
}
