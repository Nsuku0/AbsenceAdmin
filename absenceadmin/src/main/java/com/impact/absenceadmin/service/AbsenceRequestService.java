package com.impact.absenceadmin.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.impact.absenceadmin.dto.AbsenceRequestDTO;
import com.impact.absenceadmin.model.AbsenceRequest;
import com.impact.absenceadmin.model.AbsenceBalance;
import com.impact.absenceadmin.model.User;
import com.impact.absenceadmin.repository.AbsenceRequestRepository;
import com.impact.absenceadmin.repository.AbsenceBalanceRepository;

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
                a.getUpdatedAt()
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
                a.getUpdatedAt()
            ))
            .toList();
    }



    public List<AbsenceRequest> getRequestsByUser(User user) {
        return absenceRequestRepository.findByUser(user);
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

    public AbsenceRequest updateRequestStatus(Long requestId, AbsenceRequest.Status status) {
        Optional<AbsenceRequest> optionalRequest = absenceRequestRepository.findById(requestId);
        if (optionalRequest.isPresent()) {
            AbsenceRequest request = optionalRequest.get();
            request.setStatus(status);
            return absenceRequestRepository.save(request);
        }
        throw new IllegalArgumentException("AbsenceRequest with id " + requestId + " not found");
    }

    public void deleteRequest(Long requestId) {
        absenceRequestRepository.deleteById(requestId);
    }
}
