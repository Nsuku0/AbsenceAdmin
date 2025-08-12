package com.impact.absenceadmin.controller;

import com.impact.absenceadmin.model.AbsenceBalance;
import com.impact.absenceadmin.repository.UserRepository;
import com.impact.absenceadmin.service.AbsenceBalanceService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/*
 * Controller for handling absence balance related requests.
 * Provides endpoints to retrieve the current user's absence balance.  
 * This controller is secured and requires authentication.
 * Example usage:
 * GET /api/absence-balance/        
 * Returns the absence balance for the authenticated user.
 * This controller is part of the absence management system and is used to manage user absence balances.
 * It is typically used in conjunction with the AbsenceBalanceService to perform operations related to absence balances.
 * The controller is annotated with @RestController and @RequestMapping to define the base path for the endpoints.
 * The getMyBalance method retrieves the authenticated user's absence balance and returns it in the response.   
 * It uses the AbsenceBalanceService to fetch the balance and the UserRepository to find the user by username.
 * The controller is designed to be used in a Spring Boot application and leverages Spring Security for authentication.
 * It is a part of the absence management module of the application.
 * This controller is responsible for handling requests related to absence balances.
 * It provides an endpoint to retrieve the absence balance for the currently authenticated user.
 * It uses the AbsenceBalanceService to interact with the absence balance data and the UserRepository to find the user.
 * 
 */

@RestController
@RequestMapping("/api/absence-balance")
public class AbsenceBalanceController {

    private final AbsenceBalanceService absenceBalanceService;
    private final UserRepository userRepository;

    public AbsenceBalanceController(AbsenceBalanceService absenceBalanceService, UserRepository userRepository) {
        this.absenceBalanceService = absenceBalanceService;
        this.userRepository = userRepository;
    }

    @GetMapping("/")
    public ResponseEntity<?> getMyBalance() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        return userRepository.findByUsername(username)
            .map(user -> {
                AbsenceBalance balance = absenceBalanceService.getLeaveBalance(user);
                return ResponseEntity.ok(balance);
            })
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
}

