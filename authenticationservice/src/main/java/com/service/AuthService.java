package com.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.exception.BadRequestException;
import com.exception.DuplicateResourceException;
import com.exception.ForbiddenException;
import com.exception.UnauthorizedException;
import com.model.User;
import com.repo.UserRepo;

@Service
public class AuthService {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepo userRepo,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public Map<String, Object> signup(User user) {

        if (user.getUsername() == null ||
                user.getUsername().isBlank()) {

            throw new BadRequestException("Username is required");
        }

        if (user.getEmail() == null ||
                user.getEmail().isBlank()) {

            throw new BadRequestException("Email is required");
        }

        if (user.getPassword() == null ||
                user.getPassword().isBlank()) {

            throw new BadRequestException("Password is required");
        }

        if (userRepo.existsByUsername(user.getUsername())) {

            throw new DuplicateResourceException(
                    "Username already exists");
        }

        if (userRepo.existsByEmail(user.getEmail())) {

            throw new DuplicateResourceException(
                    "Email already exists");
        }

        // Encrypt password
        user.setPassword(
                passwordEncoder.encode(user.getPassword())
        );

        // Default role if not provided
        if (user.getRole() == null || user.getRole().isBlank()) {
            user.setRole("USER");
        }

        // Default status if not provided
        if (user.getStatus() == null || user.getStatus().isBlank()) {
            user.setStatus("ACTIVE");
        }

        User savedUser = userRepo.save(user);

        Map<String, Object> response = new HashMap<>();

        response.put(
                "message",
                "User registered successfully"
        );

        response.put(
                "userId",
                savedUser.getUserId()
        );

        response.put(
                "username",
                savedUser.getUsername()
        );

        response.put(
                "email",
                savedUser.getEmail()
        );

        response.put(
                "role",
                savedUser.getRole()
        );

        response.put(
                "status",
                savedUser.getStatus()
        );

        return response;
    }

    // ==========================
    // LOGIN
    // ==========================

    public Map<String, Object> login(
            String username,
            String password) {

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new BadRequestException("Username and password are required");
        }

        User user = userRepo
                .findByUsername(username)
                .orElseThrow(() ->
                        new UnauthorizedException(
                                "Invalid username or password"
                        )
                );

        // Check password
        if (!passwordEncoder.matches(
                password,
                user.getPassword())) {

            throw new UnauthorizedException(
                    "Invalid username or password"
            );
        }

        // Check account status
        if (!"ACTIVE".equalsIgnoreCase(
                user.getStatus())) {

            throw new ForbiddenException(
                    "User account is not active"
            );
        }

        // Generate JWT
        String token =
                jwtService.generateToken(user);

        Map<String, Object> response =
                new HashMap<>();

        response.put(
                "message",
                "Login successful"
        );

        response.put(
                "token",
                token
        );

        response.put(
                "userId",
                user.getUserId()
        );

        response.put(
                "username",
                user.getUsername()
        );

        response.put(
                "email",
                user.getEmail()
        );

        response.put(
                "role",
                user.getRole()
        );

        return response;
    }

    public java.util.List<Map<String, Object>> getAllUsers() {
        return userRepo.findAll().stream().map(u -> {
            Map<String, Object> map = new HashMap<>();
            map.put("userId", u.getUserId());
            map.put("username", u.getUsername());
            map.put("email", u.getEmail());
            map.put("role", u.getRole());
            map.put("status", u.getStatus());
            return map;
        }).collect(java.util.stream.Collectors.toList());
    }
}
