package com.impact.absenceadmin.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

/*
 * Data Transfer Object for creating an absence request.
 * Contains fields for user ID, start date, and end date.
 * This DTO is used in the AbsenceRequestController to create new absence requests.
 */
public class CreateAbsenceRequestDTO {
    private Long userId;

    @NotNull
    private LocalDate startDate;
    @NotNull
    private LocalDate endDate;

    // Getters and setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
}