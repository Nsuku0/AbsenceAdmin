package com.impact.absenceadmin.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.impact.absenceadmin.model.AbsenceRequest;

import java.time.LocalDate;
import java.util.List;
import com.impact.absenceadmin.model.User;

public interface AbsenceRequestRepository extends JpaRepository<AbsenceRequest, Long> {
    
    // Find all absence requests by a specific user
    List<AbsenceRequest> findByUser(User user);

    // Find all requests by user and status
    List<AbsenceRequest> findByUserAndStatus(User user, AbsenceRequest.Status status);

    // Find all absence requests by status
    List<AbsenceRequest> findByStatus(AbsenceRequest.Status status);

    // Find overlapping absence requests for a user within a date range
    @Query("""
        SELECT a FROM AbsenceRequest a
        WHERE a.user = :user
          AND a.status <> 'REJECTED'
          AND (a.startDate <= :endDate AND a.endDate >= :startDate)
        """)
    List<AbsenceRequest> findOverlappingRequests(
        @Param("user") User user,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    @Query("""
    SELECT a FROM AbsenceRequest a
    WHERE a.status IN ('PENDING', 'APPROVED')
    ORDER BY a.startDate
    """)
    List<AbsenceRequest> findActiveRequestsOrderedByStartDate();


}
