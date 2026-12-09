package com.warteg.model;

import java.time.LocalDate;

public record WeeklyReport(LocalDate startDate, LocalDate endDate, double totalIncome, double totalExpense, double balance, double totalUnpaidDebt) {
}
