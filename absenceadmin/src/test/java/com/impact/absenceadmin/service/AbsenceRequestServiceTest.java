package com.impact.absenceadmin.service;

import com.impact.absenceadmin.model.AbsenceBalance;
import com.impact.absenceadmin.model.AbsenceRequest;
import com.impact.absenceadmin.model.User;
import com.impact.absenceadmin.repository.AbsenceBalanceRepository;
import com.impact.absenceadmin.repository.AbsenceRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AbsenceRequestServiceTest {

    private AbsenceRequestRepository absenceRequestRepository;
    private AbsenceBalanceRepository absenceBalanceRepository;
    private AbsenceBalanceService absenceBalanceService;
    private AbsenceRequestService service;

    @BeforeEach
    void setUp() {
        absenceRequestRepository = mock(AbsenceRequestRepository.class);
        absenceBalanceRepository = mock(AbsenceBalanceRepository.class);
        absenceBalanceService = mock(AbsenceBalanceService.class);
        service = new AbsenceRequestService(absenceRequestRepository, absenceBalanceRepository, absenceBalanceService);
    }

    @Test
    void createRequest_Success() {
        User user = new User();
        user.setUsername("testuser");
        AbsenceBalance balance = new AbsenceBalance();
        balance.setRemainingDays(10);

        when(absenceBalanceRepository.findByUser(user)).thenReturn(Optional.of(balance));
        when(absenceRequestRepository.findOverlappingRequests(eq(user), any(), any())).thenReturn(Collections.emptyList());
        when(absenceRequestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        AbsenceRequest result = service.createRequest(user, LocalDate.now(), LocalDate.now().plusDays(2));
        assertEquals(user, result.getUser());
        assertEquals(3, result.getDaysRequested());
        assertEquals(AbsenceRequest.Status.PENDING, result.getStatus());
        verify(absenceBalanceService).updateRemainingDays(eq(user), eq(3), eq(AbsenceRequest.Status.PENDING));
    }

    @Test
    void createRequest_EndDateBeforeStartDate_ThrowsException() {
        User user = new User();
        user.setUsername("testuser");
        Exception ex = assertThrows(IllegalArgumentException.class, () ->
                service.createRequest(user, LocalDate.now(), LocalDate.now().minusDays(1)));
        assertTrue(ex.getMessage().contains("End date cannot be earlier"));
    }

    @Test
    void createRequest_InsufficientBalance_ThrowsException() {
        User user = new User();
        user.setUsername("testuser");
        AbsenceBalance balance = new AbsenceBalance();
        balance.setRemainingDays(1);

        when(absenceBalanceRepository.findByUser(user)).thenReturn(Optional.of(balance));

        Exception ex = assertThrows(IllegalArgumentException.class, () ->
                service.createRequest(user, LocalDate.now(), LocalDate.now().plusDays(2)));
        assertTrue(ex.getMessage().contains("Not enough leave days"));
    }

    @Test
    void createRequest_OverlappingRequest_ThrowsException() {
        User user = new User();
        user.setUsername("testuser");
        AbsenceBalance balance = new AbsenceBalance();
        balance.setRemainingDays(10);

        when(absenceBalanceRepository.findByUser(user)).thenReturn(Optional.of(balance));
        when(absenceRequestRepository.findOverlappingRequests(eq(user), any(), any()))
                .thenReturn(List.of(new AbsenceRequest()));

        Exception ex = assertThrows(IllegalArgumentException.class, () ->
                service.createRequest(user, LocalDate.now(), LocalDate.now().plusDays(2)));
        assertTrue(ex.getMessage().contains("overlaps"));
    }

    @Test
    void createRequest_NoAbsenceBalance_ThrowsException() {
        User user = new User();
        user.setUsername("testuser");
        when(absenceBalanceRepository.findByUser(user)).thenReturn(Optional.empty());

        Exception ex = assertThrows(IllegalArgumentException.class, () ->
                service.createRequest(user, LocalDate.now(), LocalDate.now().plusDays(2)));
        assertTrue(ex.getMessage().contains("AbsenceBalance not found"));
    }

    @Test
    void updateRequestStatus_RequestNotFound_ThrowsException() {
        when(absenceRequestRepository.findById(1L)).thenReturn(Optional.empty());
        Exception ex = assertThrows(IllegalArgumentException.class, () ->
                service.updateRequestStatus(1L, AbsenceRequest.Status.APPROVED, new User()));
        assertTrue(ex.getMessage().contains("not found"));
    }

    @Test
    void updateRequestStatus_Success() {
        AbsenceRequest request = new AbsenceRequest();
        request.setId(1L);
        request.setStatus(AbsenceRequest.Status.PENDING);

        when(absenceRequestRepository.findById(1L)).thenReturn(Optional.of(request));
        when(absenceRequestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        User manager = new User();
        AbsenceRequest updated = service.updateRequestStatus(1L, AbsenceRequest.Status.APPROVED, manager);

        assertEquals(AbsenceRequest.Status.APPROVED, updated.getStatus());
        assertEquals(manager, updated.getResolvedBy());
        assertNotNull(updated.getUpdatedAt());
    }
}