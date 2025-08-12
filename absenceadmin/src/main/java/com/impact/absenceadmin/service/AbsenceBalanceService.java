package com.impact.absenceadmin.service;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.impact.absenceadmin.model.AbsenceBalance;
import com.impact.absenceadmin.model.AbsenceRequest;
import com.impact.absenceadmin.model.User;
import com.impact.absenceadmin.repository.AbsenceBalanceRepository;

/*
 * AbsenceBalanceService provides methods to manage absence balances for users.
 * It includes functionality to initialize leave balances, update remaining days based on absence requests, and retrieve the current leave balance for a user.
 * This service is typically used in conjunction with the AbsenceRequestService to handle leave requests and manage leave balances accordingly.
 * The service ensures that leave balances are correctly updated based on the status of absence requests (e.g., pending, approved, rejected).
 * It also handles the initialization of leave balances for new users and resets the balance at the start of a new year.
 */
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
    public AbsenceBalance updateRemainingDays(User user, int days, AbsenceRequest.Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Status must not be null");
        }
        AbsenceBalance balance = absenceBalanceRepository.findByUser(user)
            .orElseThrow(() -> new IllegalArgumentException("Leave balance not found"));

        int updatedDays = balance.getRemainingDays();

        switch (status) {
            case PENDING:
                updatedDays -= days;
                if (updatedDays < 0) {
                throw new IllegalArgumentException("Insufficient leave days");
            }
                break;

            case REJECTED:
                updatedDays += days;
                break;

            case APPROVED:
                break;

            default:
                throw new IllegalArgumentException("Unsupported status: " + status);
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
