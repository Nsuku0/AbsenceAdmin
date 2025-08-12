package com.impact.absenceadmin.service;

import com.impact.absenceadmin.model.AbsenceBalance;
import com.impact.absenceadmin.model.AbsenceRequest;
import com.impact.absenceadmin.model.User;
import com.impact.absenceadmin.repository.AbsenceBalanceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AbsenceBalanceServiceTest {

    private AbsenceBalanceRepository absenceBalanceRepository;
    private AbsenceBalanceService service;

    @BeforeEach
    void setUp() {
        absenceBalanceRepository = mock(AbsenceBalanceRepository.class);
        service = new AbsenceBalanceService(absenceBalanceRepository);
    }

    @Test
    void initializeLeaveBalance_SetsCorrectDefaults() {
        User user = new User();
        
        when(absenceBalanceRepository.save(any(AbsenceBalance.class))).thenAnswer(inv -> inv.getArgument(0));

        AbsenceBalance result = service.initializeLeaveBalance(user);

        assertEquals(user, result.getUser());
        assertEquals(LocalDate.now().getYear(), result.getBalanceYear());
        assertEquals(AbsenceBalance.TOTAL_DAYS, result.getRemainingDays());
        verify(absenceBalanceRepository).save(any(AbsenceBalance.class));
    }

    @Test
    void updateRemainingDays_Pending_DecreasesDays() {
        User user = new User();
        AbsenceBalance balance = new AbsenceBalance();
        balance.setRemainingDays(10);
        when(absenceBalanceRepository.findByUser(user)).thenReturn(Optional.of(balance));
        when(absenceBalanceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        AbsenceBalance updated = service.updateRemainingDays(user, 3, AbsenceRequest.Status.PENDING);
        assertEquals(7, updated.getRemainingDays());
    }

    @Test
    void updateRemainingDays_Pending_InsufficientDays_Throws() {
        User user = new User();
        AbsenceBalance balance = new AbsenceBalance();
        balance.setRemainingDays(2);
        when(absenceBalanceRepository.findByUser(user)).thenReturn(Optional.of(balance));

        assertThrows(IllegalArgumentException.class, () ->
                service.updateRemainingDays(user, 3, AbsenceRequest.Status.PENDING));
    }

    @Test
    void updateRemainingDays_Rejected_IncreasesDays() {
        User user = new User();
        AbsenceBalance balance = new AbsenceBalance();
        balance.setRemainingDays(5);
        when(absenceBalanceRepository.findByUser(user)).thenReturn(Optional.of(balance));
        when(absenceBalanceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        AbsenceBalance updated = service.updateRemainingDays(user, 2, AbsenceRequest.Status.REJECTED);
        assertEquals(7, updated.getRemainingDays());
    }

    @Test
    void updateRemainingDays_Approved_DoesNotChangeDays() {
        User user = new User();
        AbsenceBalance balance = new AbsenceBalance();
        balance.setRemainingDays(8);
        when(absenceBalanceRepository.findByUser(user)).thenReturn(Optional.of(balance));
        when(absenceBalanceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        AbsenceBalance updated = service.updateRemainingDays(user, 2, AbsenceRequest.Status.APPROVED);
        assertEquals(8, updated.getRemainingDays());
    }

    @Test
    void updateRemainingDays_UnknownStatus_Throws() {
        User user = new User();
        AbsenceBalance balance = new AbsenceBalance();
        balance.setRemainingDays(8);
        when(absenceBalanceRepository.findByUser(user)).thenReturn(Optional.of(balance));

        assertThrows(IllegalArgumentException.class, () ->
                service.updateRemainingDays(user, 2, null));
    }

    @Test
    void updateRemainingDays_NoBalance_Throws() {
        User user = new User();
        when(absenceBalanceRepository.findByUser(user)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                service.updateRemainingDays(user, 2, AbsenceRequest.Status.PENDING));
    }

    @Test
    void getLeaveBalance_ExistingCurrentYear_ReturnsBalance() {
        User user = new User();
        AbsenceBalance balance = new AbsenceBalance();
        balance.setBalanceYear(LocalDate.now().getYear());
        balance.setRemainingDays(5);
        when(absenceBalanceRepository.findByUser(user)).thenReturn(Optional.of(balance));
        when(absenceBalanceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        AbsenceBalance result = service.getLeaveBalance(user);
        assertEquals(5, result.getRemainingDays());
        assertEquals(LocalDate.now().getYear(), result.getBalanceYear());
    }

    @Test
    void getLeaveBalance_ExistingOldYear_ResetsBalance() {
        User user = new User();
        AbsenceBalance balance = new AbsenceBalance();
        balance.setBalanceYear(LocalDate.now().getYear() - 1);
        balance.setRemainingDays(2);
        when(absenceBalanceRepository.findByUser(user)).thenReturn(Optional.of(balance));
        when(absenceBalanceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        AbsenceBalance result = service.getLeaveBalance(user);
        assertEquals(AbsenceBalance.TOTAL_DAYS, result.getRemainingDays());
        assertEquals(LocalDate.now().getYear(), result.getBalanceYear());
    }

    @Test
    void getLeaveBalance_NoBalance_InitializesNew() {
        User user = new User();
        AbsenceBalance newBalance = new AbsenceBalance();
        newBalance.setUser(user);
        newBalance.setBalanceYear(LocalDate.now().getYear());
        newBalance.setRemainingDays(AbsenceBalance.TOTAL_DAYS);

        when(absenceBalanceRepository.findByUser(user)).thenReturn(Optional.empty());
        when(absenceBalanceRepository.save(any())).thenReturn(newBalance);

        AbsenceBalance result = service.getLeaveBalance(user);
        assertEquals(user, result.getUser());
        assertEquals(LocalDate.now().getYear(), result.getBalanceYear());
        assertEquals(AbsenceBalance.TOTAL_DAYS, result.getRemainingDays());
    }
}