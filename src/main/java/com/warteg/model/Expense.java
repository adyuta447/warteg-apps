package com.warteg.model;

import java.time.LocalDate;

/** Bagian: Dinda Aulia */
public class Expense extends Transaction {

    public static final String Type = "Pengeluaran";

    public Expense(int id, LocalDate date, double amount, String category, String note, User user) {
        super(id, date, amount, category, note, user);
    }

    public String getType() {
        return Type;
    }

    public double cashEffect() {
        return -getAmount();
    }
}
