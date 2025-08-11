package com.impact.absenceadmin.service;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.impact.absenceadmin.model.AbsenceBalance;
import com.impact.absenceadmin.model.User;
import com.impact.absenceadmin.repository.AbsenceBalanceRepository;

@Service
public class AbsenceBalanceService {

    private final AbsenceBalanceRepository absenceBalanceRepository;

    public AbsenceBalanceService(AbsenceBalanceRepository leaveBalanceRepository) {
        this.absenceBalanceRepository = leaveBalanceRepository;
    }

    // Initialize leave balance for new user
    public AbsenceBalance initializeLeaveBalance(User user) {
        AbsenceBalance balance = new AbsenceBalance();
        balance.setUser(user);
        balance.setBalanceYear(LocalDate.now().getYear());
        balance.setRemainingDays(AbsenceBalance.TOTAL_DAYS);
        return absenceBalanceRepository.save(balance);
    }

    // Update remaining days (e.g., after approval or cancellation)
    public AbsenceBalance updateRemainingDays(User user, int daysUsed) {
        AbsenceBalance balance = absenceBalanceRepository.findByUser(user)
            .orElseThrow(() -> new IllegalArgumentException("Leave balance not found"));

        int updatedDays = balance.getRemainingDays() - daysUsed;
        if (updatedDays < 0) {
            throw new IllegalArgumentException("Insufficient leave days");
        }
        balance.setRemainingDays(updatedDays);
        return absenceBalanceRepository.save(balance);
    }
    
    public AbsenceBalance getLeaveBalance(User user) {
        AbsenceBalance balance = absenceBalanceRepository.findByUser(user)
                .orElseGet(() -> initializeLeaveBalance(user));

        int currentYear = LocalDate.now().getYear();
        if (balance.getBalanceYear() < currentYear) {
            balance.setBalanceYear(currentYear);
            balance.setRemainingDays(AbsenceBalance.TOTAL_DAYS);
        }

        return absenceBalanceRepository.save(balance);
    }
}
