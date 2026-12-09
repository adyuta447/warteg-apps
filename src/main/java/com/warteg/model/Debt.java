package com.warteg.model;

import java.time.LocalDate;

import com.warteg.exception.AppException;

/** Bagian: Danar Pramudya */
public class Debt {

    private int id;
    private final Customer customer;
    private final LocalDate date;
    private final LocalDate dueDate;
    private final double amount;
    private double remaining;
    private DebtStatus status;
    private final String note;

    public Debt(Customer customer, double amount, LocalDate dueDate, String note) {
        this(0, customer, LocalDate.now(), dueDate, amount, amount, DebtStatus.Belum_Lunas, note);
    }

    public Debt(int id, Customer customer, LocalDate date, LocalDate dueDate,
                double amount, double remaining, DebtStatus status, String note) {
        if (amount <= 0) {
            throw new AppException("Nominal utang harus lebih dari 0");
        }
        if (dueDate == null) {
            throw new AppException("Tanggal jatuh tempo wajib diisi");
        }
        this.id = id;
        this.customer = customer;
        this.date = date;
        this.dueDate = dueDate;
        this.amount = amount;
        this.remaining = remaining;
        this.status = status;
        this.note = note;
    }

    public double pay(double payment) {
        if (payment <= 0) {
            throw new AppException("Nominal pembayaran tidak valid");
        }
        double used = Math.min(payment, remaining);
        remaining -= used;
        if (remaining == 0) {
            status = DebtStatus.Lunas;
        }
        return used;
    }

    public boolean isPaid() {
        return status == DebtStatus.Lunas;
    }

    public boolean isDue() {
        return !isPaid() && !dueDate.isAfter(LocalDate.now());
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

    public LocalDate getDate() {
        return date;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public double getAmount() {
        return amount;
    }

    public double getRemaining() {
        return remaining;
    }

    public DebtStatus getStatus() {
        return status;
    }

    public String getNote() {
        return note;
    }
}
