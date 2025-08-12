package com.impact.absenceadmin.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.impact.absenceadmin.dto.AbsenceRequestDTO;
import com.impact.absenceadmin.model.AbsenceRequest;
import com.impact.absenceadmin.model.AbsenceBalance;
import com.impact.absenceadmin.model.User;
import com.impact.absenceadmin.repository.AbsenceRequestRepository;
import com.impact.absenceadmin.repository.AbsenceBalanceRepository;

/*
 * AbsenceRequestService provides methods to manage absence requests for users.
 * It includes functionality to create, update, and retrieve absence requests, as well as to check for overlapping requests.
 * This service is typically used in conjunction with the AbsenceBalanceService to handle leave requests and manage leave balances accordingly.
 * The service ensures that absence requests are correctly processed based on the user's leave balance and the status of the request (e.g., pending, approved, rejected).
 * It also handles the retrieval of absence requests for users and managers, and provides methods to find requests by status or user.
 */
@Service
public class AbsenceRequestService {

    private final AbsenceRequestRepository absenceRequestRepository;
    private final AbsenceBalanceRepository AbsenceBalanceRepository;
    private final AbsenceBalanceService absenceBalanceService; 

    public AbsenceRequestService(AbsenceRequestRepository absenceRequestRepository, AbsenceBalanceRepository AbsenceBalanceRepository, AbsenceBalanceService absenceBalanceService) {
        this.absenceRequestRepository = absenceRequestRepository;
        this.AbsenceBalanceRepository = AbsenceBalanceRepository;
        this.absenceBalanceService = absenceBalanceService;
    }

    public List<AbsenceRequestDTO> getAllRequests() {
        return absenceRequestRepository.findAll().stream()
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

    public List<AbsenceRequestDTO> getRequestsByStatus(AbsenceRequest.Status status) {
        return absenceRequestRepository.findByStatus(status)
            .stream()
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

    public List<AbsenceRequestDTO> getRequestsByUserAndStatus(User user, AbsenceRequest.Status status) {
        return absenceRequestRepository.findByUserAndStatus(user, status).stream()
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



    public List<AbsenceRequest> getRequestsByUser(User user) {
        return absenceRequestRepository.findByUser(user);
    }

    public List<AbsenceRequestDTO> getRequestDTOsByUser(User user) {
        List<AbsenceRequest> requests = getRequestsByUser(user);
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

    

    public Optional<AbsenceRequest> getRequestById(Long id) {
        return absenceRequestRepository.findById(id);
    }

    public AbsenceRequest createRequest(User user, LocalDate startDate, LocalDate endDate) {

        // Validate dates
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be earlier than start date");
        }

        // Calculate days requested - inclusive of both start and end dates
        long daysRequested = ChronoUnit.DAYS.between(startDate, endDate) + 1; // add 1 to include end date  

        // Fetch leave balance
        AbsenceBalance absenceBalance = AbsenceBalanceRepository.findByUser(user)
            .orElseThrow(() -> new IllegalArgumentException("AbsenceBalance not found for user: " + user.getUsername()));

        if (daysRequested > absenceBalance.getRemainingDays()) {
            throw new IllegalArgumentException(
                "Not enough leave days available. You have " + absenceBalance.getRemainingDays() + " days remaining."
            );
        }

        // Check overlapping requests
        List<AbsenceRequest> overlaps = absenceRequestRepository.findOverlappingRequests(user, startDate, endDate);
        if (!overlaps.isEmpty()) {
            throw new IllegalArgumentException("Leave request overlaps with existing leave dates");
        }

        AbsenceRequest request = new AbsenceRequest();
        request.setUser(user);
        request.setStartDate(startDate);
        request.setEndDate(endDate);
        request.setStatus(AbsenceRequest.Status.PENDING);
        request.setDaysRequested((int) daysRequested);

        // Update leave balance before approval
        absenceBalanceService.updateRemainingDays(request.getUser(), request.getDaysRequested(), request.getStatus());

        

        return absenceRequestRepository.save(request);
    }

    public AbsenceRequest updateRequestStatus(Long requestId, AbsenceRequest.Status status, User manager) {
        Optional<AbsenceRequest> optionalRequest = absenceRequestRepository.findById(requestId);
        if (optionalRequest.isPresent()) {
            AbsenceRequest request = optionalRequest.get();
            request.setStatus(status);
            request.setResolvedBy(manager);
            request.setUpdatedAt(LocalDateTime.now());

            // Update leave balance after approval/rejection
            absenceBalanceService.updateRemainingDays(request.getUser(), request.getDaysRequested(), request.getStatus());

            return absenceRequestRepository.save(request);
        }
        throw new IllegalArgumentException("AbsenceRequest with id " + requestId + " not found");
    }

   public List<List<AbsenceRequestDTO>> getOverlappingRequestsAcrossUsers() {
        List<AbsenceRequest> requests = absenceRequestRepository.findActiveRequestsOrderedByStartDate();

        List<List<AbsenceRequest>> overlappingGroups = new ArrayList<>();

        for (AbsenceRequest request : requests) {
            boolean addedToGroup = false;

            for (List<AbsenceRequest> group : overlappingGroups) {
                if (group.stream().anyMatch(r -> datesOverlap(r.getStartDate(), r.getEndDate(), request.getStartDate(), request.getEndDate()))) {
                    group.add(request);
                    addedToGroup = true;
                    break;
                }
            }

            if (!addedToGroup) {
                List<AbsenceRequest> newGroup = new ArrayList<>();
                newGroup.add(request);
                overlappingGroups.add(newGroup);
            }
        }

        // Filter out groups with only 1 request (no overlap)
        overlappingGroups = overlappingGroups.stream()
            .filter(group -> group.size() > 1)
            .collect(Collectors.toList());

        // Map to DTO
        return overlappingGroups.stream()
            .map(group -> group.stream()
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
                .toList())
            .toList();
    }

    private boolean datesOverlap(LocalDate start1, LocalDate end1, LocalDate start2, LocalDate end2) {
        return !start1.isAfter(end2) && !end1.isBefore(start2);
    }



    
}
