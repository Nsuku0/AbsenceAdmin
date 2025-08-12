package com.impact.absenceadmin.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;

/*
 * Model class representing an absence balance for a user.
 * Contains fields for user, balance year, and remaining days.
 * This class is used to track the leave balance of users in the application.
 * It includes methods to get and set the balance year, remaining days, and user associated with the balance.
 * The total number of leave days is defined as a constant.
 * This class is typically used in conjunction with the AbsenceBalanceService to manage leave balances.
 */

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

