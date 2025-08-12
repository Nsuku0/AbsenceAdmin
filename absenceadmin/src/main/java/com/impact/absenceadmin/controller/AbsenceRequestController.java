package com.impact.absenceadmin.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.impact.absenceadmin.dto.AbsenceRequestDTO;
import com.impact.absenceadmin.dto.CreateAbsenceRequestDTO;
import com.impact.absenceadmin.model.AbsenceRequest;
import com.impact.absenceadmin.model.User;
import com.impact.absenceadmin.repository.UserRepository;
import com.impact.absenceadmin.service.AbsenceRequestService;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;

/*
 * Controller for handling absence request related operations.
 * Provides endpoints to create, retrieve, and manage absence requests.
 * This controller is secured and requires authentication.
 * Example usage:
 * GET /api/absence/my-requests
 * Returns the absence requests for the authenticated user.
 * This controller is part of the absence management system and is used to manage user absence requests.
 * It is typically used in conjunction with the AbsenceRequestService to perform operations related to absence requests.
 * The controller is annotated with @RestController and @RequestMapping to define the base path for the endpoints.
 */

@RestController
@RequestMapping("/api/absence")
public class AbsenceRequestController {

    private final AbsenceRequestService absenceRequestService;

    // Inject UserRepository to fetch User by username
    private final UserRepository userRepository;

    public AbsenceRequestController(AbsenceRequestService absenceRequestService, UserRepository userRepository) {
        this.absenceRequestService = absenceRequestService;
        this.userRepository = userRepository;
    }

    @GetMapping("/my-requests")
    public ResponseEntity<List<AbsenceRequestDTO>> getMyRequests(Authentication auth) {
        String username = auth.getName();
        return userRepository.findByUsername(username)
            .map(user -> ResponseEntity.ok(absenceRequestService.getRequestDTOsByUser(user)))
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/my-requests/status/{status}")
    public ResponseEntity<List<AbsenceRequestDTO>> getMyRequestsByStatus(@PathVariable AbsenceRequest.Status status, Authentication auth) {
        String username = auth.getName();
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
    
        List<AbsenceRequestDTO> requests = absenceRequestService.getRequestsByUserAndStatus(user, status);

        return ResponseEntity.ok(requests);
    }

    // Create a new absence request
    @PostMapping("/request")
    public ResponseEntity<?> createRequest(@Valid @RequestBody CreateAbsenceRequestDTO requestDTO, Authentication authentication) {
        try {

            // Extract the username from the Authentication object
            String username = authentication.getName();

            // Fetch the User entity by username
            User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

            AbsenceRequest newRequest = absenceRequestService.createRequest(user, requestDTO.getStartDate(), requestDTO.getEndDate());
            return ResponseEntity.ok(newRequest);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to create absence request: " + e.getMessage());
        }
    }

}


