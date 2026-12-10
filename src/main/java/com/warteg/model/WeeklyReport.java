package com.warteg.model;

import java.time.LocalDate;
import java.util.List;

/** Bagian: Dinda Aulia */
public record WeeklyReport(LocalDate startDate, LocalDate endDate, double totalIncome, double totalExpense, double balance, double totalUnpaidDebt, List<Transaction> transactions) {
}
