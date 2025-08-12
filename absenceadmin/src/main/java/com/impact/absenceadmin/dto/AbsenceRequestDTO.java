package com.impact.absenceadmin.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.impact.absenceadmin.model.AbsenceRequest.Status;

import io.micrometer.common.lang.NonNull;
import jakarta.validation.constraints.NotNull;

/*
 * Data Transfer Object for Absence Request.
 * Used to transfer absence request data between layers.
 * Contains fields for request details, status, and timestamps.
 * This DTO is used in the AbsenceRequestController to return absence request information.
 */

public class AbsenceRequestDTO {
    private Long id;
    private String username;

    @NonNull
    private LocalDate startDate;
    @NotNull
    private LocalDate endDate;
    @NotNull
    private int daysRequested;
    private Status status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String resolvedBy; 

    public AbsenceRequestDTO(Long id, String username, LocalDate startDate, LocalDate endDate,
         int daysRequested, Status status, LocalDateTime createdAt, LocalDateTime updatedAt, String resolvedBy) {
        this.id = id;
        this.username = username;
        this.startDate = startDate;
        this.endDate = endDate;
        this.daysRequested = daysRequested;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.resolvedBy = resolvedBy;
        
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