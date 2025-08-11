package com.impact.absenceadmin.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.impact.absenceadmin.model.AbsenceBalance;
import com.impact.absenceadmin.model.User;

public interface AbsenceBalanceRepository extends JpaRepository<AbsenceBalance, Long> {
    Optional<AbsenceBalance> findByUser(User user);
    
}




