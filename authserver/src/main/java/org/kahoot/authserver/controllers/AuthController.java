package org.kahoot.authserver.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.kahoot.authserver.entity.User;
import org.kahoot.authserver.repository.UserRepository;
import org.kahoot.authserver.dto.*;
import org.kahoot.authserver.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Operation(summary = "User signup", description = "Register a new user account")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User registered successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input or user already exists")
    })
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody UserRegistration registration) {
        log.info("REQUEST: POST /api/auth/signup - User signup: username='{}', email='{}'",
                registration.getUsername(), registration.getEmail());
        // Check if username already exists
        if (userRepository.existsByUsername(registration.getUsername())) {
            log.info("Username already exists: {}", registration.getUsername());
            return ResponseEntity.badRequest()
                .body(new ApiError("Username already exists"));
        }

        // Check if email already exists
        if (userRepository.existsByEmail(registration.getEmail())) {
            log.info("Email already exists: {}", registration.getEmail());
            return ResponseEntity.badRequest()
                .body(new ApiError("Email already exists"));
        }
        // Create new user
        User newUser = new User(
            registration.getUsername(),
            registration.getEmail(),
            registration.getPassword(), // In production, this should be hashed
            registration.getFirstName(),
            registration.getLastName()
        );
        User savedUser = userRepository.save(newUser);
        log.info("User saved: {}", savedUser);
        // Convert to response DTO (without password)
        UserResponse userResponse = new UserResponse(
            savedUser.getId(),
            savedUser.getUsername(),
            savedUser.getEmail(),
            savedUser.getFirstName(),
            savedUser.getLastName()
        );
        // Generate JWT token
        String token = jwtUtil.generateToken(savedUser.getId(), savedUser.getUsername(), savedUser.getEmail());
        return ResponseEntity.ok(new LoginResponse(true, "Registration successful", userResponse, token));
    }

    @Operation(summary = "User login", description = "Authenticate user with username/email and password")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody UserLogin loginRequest) {
        log.info("REQUEST: POST /login - User login: usernameOrEmail='{}'",
                loginRequest.getUsernameOrEmail());
        // Find user by username or email
        Optional<User> userOptional = findUserByUsernameOrEmail(loginRequest.getUsernameOrEmail());
        if (userOptional.isEmpty()) {
            log.info("User not found: {}", loginRequest.getUsernameOrEmail());
            return ResponseEntity.ok(LoginResponse.failure("User not found"));
        }

        User user = userOptional.get();
        log.info("User found: {}", user);

        // Check password (in production, compare with hashed password)
        if (!user.getPassword().equals(loginRequest.getPassword())) {
            log.info("Invalid password for user: {}", user.getUsername());
            return ResponseEntity.ok(LoginResponse.failure("Invalid password"));
        }

        // Create user response
        UserResponse userResponse = new UserResponse(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getFirstName(),
            user.getLastName()
        );
        // Generate JWT token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getEmail());
        log.info("Login successful for user: {}", user.getUsername());
        return ResponseEntity.ok(LoginResponse.success(userResponse, token));
    }

    @Operation(summary = "Validate token", description = "Validate a JWT token and return user info if valid")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Token is valid"),
            @ApiResponse(responseCode = "401", description = "Invalid or expired token")
    })
    @PostMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String bearerToken) {
        String token = bearerToken.substring(7); // Remove "Bearer " prefix
        if (!jwtUtil.isTokenValid(token) || jwtUtil.isTokenExpired(token)) {
            return ResponseEntity.status(401).body(new ApiError("Invalid or expired token"));
        }
        Long userId = jwtUtil.extractUserId(token);
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(new ApiError("User not found"));
        }
        User user = userOpt.get();
        UserResponse userResponse = new UserResponse(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getFirstName(),
            user.getLastName()
        );
        return ResponseEntity.ok(new LoginResponse(true, "Token is valid", userResponse, token));
    }

    private Optional<User> findUserByUsernameOrEmail(String email) {
       return userRepository.findByEmail(email);
    }

    // Simple error response class
    public static class ApiError {
        private String message;
        public ApiError(String message) {
            this.message = message;
        }
        public String getMessage() {
            return message;
        }
        public void setMessage(String message) {
            this.message = message;
        }
    }
} 