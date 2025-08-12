package com.impact.absenceadmin.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.impact.absenceadmin.dto.AbsenceRequestDTO;
import com.impact.absenceadmin.model.AbsenceRequest;
import com.impact.absenceadmin.model.User;
import com.impact.absenceadmin.repository.UserRepository;
import com.impact.absenceadmin.service.AbsenceRequestService;

@RestController
@RequestMapping("/api/manager/absence")
public class ManagerAbsenceController {

    private final AbsenceRequestService absenceRequestService;

    // Inject UserRepository to fetch User by username
    private final UserRepository userRepository;

    public ManagerAbsenceController(AbsenceRequestService absenceRequestService, UserRepository userRepository) {
        this.absenceRequestService = absenceRequestService;
        this.userRepository = userRepository;
    }

    // Get all absence requests for employees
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

    // Get absence requests by status
     @GetMapping("/status/{status}")
    public List<AbsenceRequestDTO> getRequestsByStatus(@PathVariable AbsenceRequest.Status status) {
        return absenceRequestService.getRequestsByStatus(status);
    }

    // Update request status (e.g., approve/reject)
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestParam AbsenceRequest.Status status,
                                          Authentication authentication) {
        try {
            com.impact.absenceadmin.security.CustomUserDetails customUser =
            (com.impact.absenceadmin.security.CustomUserDetails) authentication.getPrincipal();

            User manager = customUser.getUser();

            // Fetch the request first to check its current status
            Optional<AbsenceRequest> optionalRequest = absenceRequestService.getRequestById(id);
            if (optionalRequest.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            AbsenceRequest request = optionalRequest.get();
            if (request.getStatus() == AbsenceRequest.Status.APPROVED || request.getStatus() == AbsenceRequest.Status.REJECTED) {
                return ResponseEntity.badRequest().body("A request has already been actioned.");
            }

            AbsenceRequest updatedRequest = absenceRequestService.updateRequestStatus(id, status, manager);

            // Map to DTO before returning
            AbsenceRequestDTO dto = new AbsenceRequestDTO(
                updatedRequest.getId(),
                updatedRequest.getUser().getUsername(),
                updatedRequest.getStartDate(),
                updatedRequest.getEndDate(),
                updatedRequest.getDaysRequested(),
                updatedRequest.getStatus(),
                updatedRequest.getCreatedAt(),
                updatedRequest.getUpdatedAt(),
                updatedRequest.getResolvedBy() != null ? updatedRequest.getResolvedBy().getUsername() : null
            );

            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/overlapping")
    public ResponseEntity<?> getOverlappingRequestsAcrossUsers() {
        List<List<AbsenceRequestDTO>> overlappingGroups = absenceRequestService.getOverlappingRequestsAcrossUsers();
        return ResponseEntity.ok(overlappingGroups);
    }
}
