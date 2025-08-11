package com.impact.absenceadmin.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.impact.absenceadmin.dto.AbsenceRequestDTO;
import com.impact.absenceadmin.dto.CreateAbsenceRequestDTO;
import com.impact.absenceadmin.model.AbsenceRequest;
import com.impact.absenceadmin.model.User;
import com.impact.absenceadmin.repository.UserRepository;
import com.impact.absenceadmin.service.AbsenceRequestService;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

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

    // Get all absence requests
    @GetMapping
    public List<AbsenceRequestDTO> getAll() {
        return absenceRequestService.getAllRequests();
    }

    

    // Get absence requests by user ID
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getByUser(@PathVariable Long userId) {
        Optional<User> userOptional = userRepository.findById(userId);
    
        if (userOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        User user = userOptional.get();
        List<AbsenceRequest> requests = absenceRequestService.getRequestsByUser(user);
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/status/{status}")
    public List<AbsenceRequestDTO> getRequestsByStatus(@PathVariable AbsenceRequest.Status status) {
        return absenceRequestService.getRequestsByStatus(status);
    }



    // Create a new absence request
    @PostMapping("/request")
    public ResponseEntity<?> createRequest(@RequestBody CreateAbsenceRequestDTO requestDTO) {
        try {
            // Get the authentication object
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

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

    // Update request status (e.g., approve/reject)
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestParam AbsenceRequest.Status status) {
        try {
            AbsenceRequest updatedRequest = absenceRequestService.updateRequestStatus(id, status);
            return ResponseEntity.ok(updatedRequest);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Delete a request
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRequest(@PathVariable Long id) {
        absenceRequestService.deleteRequest(id);
        return ResponseEntity.noContent().build();
    }
}


