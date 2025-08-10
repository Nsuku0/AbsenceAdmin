package com.impact.absenceadmin.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;

@Entity
public class LeaveBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private User user;

    private int year;

    private int remainingDays;

    public static final int TOTAL_DAYS = 30;

    public int getTotalDays() {
        return TOTAL_DAYS;  
    }


}

