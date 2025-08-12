package com.impact.absenceadmin.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.impact.absenceadmin.model.User;
import com.impact.absenceadmin.repository.UserRepository;
import com.impact.absenceadmin.service.AbsenceBalanceService;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/*
 * Controller for handling authentication-related requests.
 * Provides endpoints for user registration.
 */

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AbsenceBalanceService absenceBalanceService; 

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, AbsenceBalanceService absenceBalanceService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.absenceBalanceService = absenceBalanceService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        userRepository.save(user);

        // Initialize absence balance for the new user

        absenceBalanceService.initializeLeaveBalance(user);


        return ResponseEntity.ok("User registered successfully");
    }

}

@Data
class RegisterRequest {
    @NotBlank
    private String username;

    @NotBlank
    private String password;

    @NotNull
    private User.Role role;
}

