package com.warteg.model;

import java.time.LocalDate;

import com.warteg.exception.AppException;

/** Bagian: Dinda Aulia */
public abstract class Transaction {

    private int id;
    private final LocalDate date;
    private final double amount;
    private final String category;
    private final String note;
    private final User user;

    protected Transaction(int id, LocalDate date, double amount, String category, String note, User user) {
        if (amount <= 0) {
            throw new AppException("Nominal harus lebih dari 0");
        }
        this.id = id;
        this.date = date;
        this.amount = amount;
        this.category = category;
        this.note = note;
        this.user = user;
    }

    public abstract String getType();

    public abstract double cashEffect();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public double getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public String getNote() {
        return note;
    }

    public User getUser() {
        return user;
    }
}
