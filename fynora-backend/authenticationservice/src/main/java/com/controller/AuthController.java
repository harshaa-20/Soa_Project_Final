package com.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.jsonwebtoken.Claims;

import com.model.User;
import com.service.AuthService;
import com.service.JwtService;

@RestController
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    // ==========================
    // SIGNUP
    // ==========================

    @PostMapping("/auth/signup")
    public ResponseEntity<Map<String, Object>> signup(
            @RequestBody User user) {

        Map<String, Object> result = authService.signup(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    // ==========================
    // LOGIN
    // ==========================

    @PostMapping("/auth/login")
    public ResponseEntity<Map<String, Object>> login(
            @RequestBody Map<String, String> request) {

        String username = request.get("username");
        String password = request.get("password");

        Map<String, Object> result = authService.login(username, password);
        return ResponseEntity.ok(result);
    }

    // ==========================
    // TOKEN VALIDATION ENDPOINT
    // ==========================

    @GetMapping("/auth/validate")
    public ResponseEntity<Map<String, Object>> validateToken(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        Map<String, Object> response = new HashMap<>();

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.put("valid", false);
            response.put("message", "Missing or malformed Authorization header");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        String token = authHeader.substring(7);

        try {
            if (jwtService.isTokenValid(token)) {
                Claims claims = jwtService.extractClaims(token);
                response.put("valid", true);
                response.put("username", claims.getSubject());
                response.put("userId", claims.get("userId"));
                response.put("role", claims.get("role"));
                return ResponseEntity.ok(response);
            } else {
                response.put("valid", false);
                response.put("message", "Token is invalid or expired");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
        } catch (Exception e) {
            response.put("valid", false);
            response.put("message", "Token validation failed: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    // ==========================
    // NORMAL PROTECTED ENDPOINT
    // ==========================

    @GetMapping("/auth/home")
    public ResponseEntity<String> home() {

        return ResponseEntity.ok("Welcome to SpendWise Authentication Service");
    }

    @GetMapping("/users")
    public ResponseEntity<java.util.List<Map<String, Object>>> getAllUsers() {
        return ResponseEntity.ok(authService.getAllUsers());
    }
}
