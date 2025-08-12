package com.impact.absenceadmin.controller;

import com.impact.absenceadmin.model.AbsenceBalance;
import com.impact.absenceadmin.repository.UserRepository;
import com.impact.absenceadmin.service.AbsenceBalanceService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/absence-balance")
public class AbsenceBalanceController {

    private final AbsenceBalanceService absenceBalanceService;
    private final UserRepository userRepository;

    public AbsenceBalanceController(AbsenceBalanceService absenceBalanceService, UserRepository userRepository) {
        this.absenceBalanceService = absenceBalanceService;
        this.userRepository = userRepository;
    }

    @GetMapping("/")
    public ResponseEntity<?> getMyBalance() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        return userRepository.findByUsername(username)
            .map(user -> {
                AbsenceBalance balance = absenceBalanceService.getLeaveBalance(user);
                return ResponseEntity.ok(balance);
            })
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
}

