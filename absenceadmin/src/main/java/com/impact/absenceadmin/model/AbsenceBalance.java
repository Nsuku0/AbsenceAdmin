package com.impact.absenceadmin.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;

@Entity
public class AbsenceBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private User user;

    private int balanceYear;

    private int remainingDays;

    public static final int TOTAL_DAYS = 30;

    public int getTotalDays() {
        return TOTAL_DAYS;  
    }

    public int getRemainingDays() {
        return remainingDays;  
    }

    public void setRemainingDays(int remainingDays) {
        this.remainingDays = remainingDays;
    }

    public int getBalanceYear() {
        return balanceYear;
    }

    public void setBalanceYear(int balanceYear) {
        this.balanceYear = balanceYear;
    }

    public void setUser(User user) {
    this.user = user;
    }

    public User getUser() {
        return user;
    }




}

