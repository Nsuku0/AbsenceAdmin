package com.impact.absenceadmin.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.impact.absenceadmin.model.AbsenceRequest.Status;

public class AbsenceRequestDTO {
    private Long id;
    private String username;
    private LocalDate startDate;
    private LocalDate endDate;
    private int daysRequested;
    private Status status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String resolvedBy; // Username of the manager who resolved the request

    public AbsenceRequestDTO(Long id, String username, LocalDate startDate, LocalDate endDate, int daysRequested, Status status, LocalDateTime createdAt, LocalDateTime updatedAt, String resolvedBy) {
        this.id = id;
        this.username = username;
        this.startDate = startDate;
        this.endDate = endDate;
        this.daysRequested = daysRequested;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        
    }

    // Getters
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public int getDaysRequested() { return daysRequested; }
    public Status getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public String getResolvedBy() {return resolvedBy;}

}