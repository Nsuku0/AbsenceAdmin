package com.impact.absenceadmin.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.impact.absenceadmin.model.AbsenceBalance;
import com.impact.absenceadmin.model.User;

/*
 * Repository interface for managing AbsenceBalance entities.
 * Provides methods to find absence balances by user.
 */
public interface AbsenceBalanceRepository extends JpaRepository<AbsenceBalance, Long> {
    Optional<AbsenceBalance> findByUser(User user);
    
}




