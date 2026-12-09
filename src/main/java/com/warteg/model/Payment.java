package com.warteg.model;

import java.time.LocalDate;

/** Bagian: Danar Pramudya */
public class Payment {

    private int id;
    private final Customer customer;
    private final Transaction transaction;
    private final LocalDate date;
    private final double amount;

    public Payment(int id, Customer customer, Transaction transaction, LocalDate date, double amount) {
        this.id = id;
        this.customer = customer;
        this.transaction = transaction;
        this.date = date;
        this.amount = amount;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Transaction getTransaction() {
        return transaction;
    }

    public LocalDate getDate() {
        return date;
    }

    public double getAmount() {
        return amount;
    }
}
