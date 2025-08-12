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

import org.springframework.security.core.Authentication;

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
    public List<AbsenceRequestDTO> getMyRequests(Authentication auth) {
        String username = auth.getName();

        // Fetch User entity by username
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Fetch absence requests for this user
        List<AbsenceRequest> requests = absenceRequestService.getRequestsByUser(user);

        // Map to DTOs
        return requests.stream()
            .map(a -> new AbsenceRequestDTO(
                a.getId(),
                a.getUser().getUsername(),
                a.getStartDate(),
                a.getEndDate(),
                a.getDaysRequested(),
                a.getStatus(),
                a.getCreatedAt(),
                a.getUpdatedAt(),
                a.getResolvedBy() != null ? a.getResolvedBy().getUsername() : null
            ))
            .toList();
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
    public ResponseEntity<?> createRequest(@RequestBody CreateAbsenceRequestDTO requestDTO, Authentication authentication) {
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


