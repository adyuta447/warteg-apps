package com.warteg.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.warteg.dao.DebtDao;
import com.warteg.dao.TransactionDao;
import com.warteg.exception.AppException;
import com.warteg.model.Income;
import com.warteg.model.Transaction;
import com.warteg.model.WeeklyReport;
import com.warteg.util.Rupiah;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

/** Bagian: Dinda Aulia */
public class ReportService {

    private final TransactionDao transactionDao;
    private final DebtDao debtDao;

    public ReportService(TransactionDao transactionDao, DebtDao debtDao) {
        this.transactionDao = transactionDao;
        this.debtDao = debtDao;
    }

    public WeeklyReport createWeeklyReport() {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(6);
        try {
            double totalIncome = 0;
            double totalExpense = 0;
            double balance = 0;
            for (Transaction transaction : transactionDao.findBetween(start, end)) {
                balance += transaction.cashEffect();
                if (transaction instanceof Income) {
                    totalIncome += transaction.getAmount();
                } else {
                    totalExpense += transaction.getAmount();
                }
            }
            return new WeeklyReport(start, end, totalIncome, totalExpense, balance, debtDao.totalRemainingAll());
        } catch (SQLException e) {
            throw new AppException("Gagal membuat laporan", e);
        }
    }

    public void exportPdf(WeeklyReport report, File file) {
        try (FileOutputStream output = new FileOutputStream(file)) {
            Document document = new Document();
            PdfWriter.getInstance(document, output);
            document.open();
            try {
                document.add(new Paragraph("Laporan Mingguan Warteg", new Font(Font.HELVETICA, 18, Font.BOLD)));
                document.add(new Paragraph("Periode: " + report.startDate() + " s.d. " + report.endDate()));
                document.add(new Paragraph(" "));

                PdfPTable table = new PdfPTable(2);
                addRow(table, "Total Pemasukan", Rupiah.format(report.totalIncome()));
                addRow(table, "Total Pengeluaran", Rupiah.format(report.totalExpense()));
                addRow(table, "Selisih", Rupiah.format(report.balance()));
                addRow(table, "Total Utang Belum Lunas", Rupiah.format(report.totalUnpaidDebt()));
                document.add(table);
            } finally {
                document.close();
            }
        } catch (IOException | DocumentException e) {
            throw new AppException("Ekspor PDF gagal: " + e.getMessage(), e);
        }
    }

    private void addRow(PdfPTable table, String label, String value) {
        table.addCell(label);
        table.addCell(value);
    }
}
