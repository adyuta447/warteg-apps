package com.warteg.view;

import com.warteg.model.WeeklyReport;
import com.warteg.service.ReportService;
import com.warteg.util.Rupiah;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

/** Bagian: Rizky Awaliyah Marroh */
public class ReportForm extends JDialog {

    private final ReportService reportService;
    private final WeeklyReport report;

    public ReportForm(JFrame owner, ReportService reportService) {
        super(owner, "Laporan Mingguan", true);
        this.reportService = reportService;
        this.report = reportService.createWeeklyReport();

        JPanel cards = new JPanel(new GridLayout(2, 2, 12, 12));
        cards.setBorder(BorderFactory.createEmptyBorder(20, 20, 16, 20));
        cards.add(FormUtils.statCard("Total Pemasukan", new JLabel(Rupiah.format(report.totalIncome()))));
        cards.add(FormUtils.statCard("Total Pengeluaran", new JLabel(Rupiah.format(report.totalExpense()))));
        cards.add(FormUtils.statCard("Selisih", new JLabel(Rupiah.format(report.balance()))));
        cards.add(FormUtils.statCard("Total Utang Belum Lunas", new JLabel(Rupiah.format(report.totalUnpaidDebt()))));

        add(FormUtils.header("Laporan Mingguan", "Periode " + report.startDate() + " s.d. " + report.endDate()),
                BorderLayout.NORTH);
        DefaultTableModel detailTable = FormUtils.transactionTableModel();
        FormUtils.fillTransactions(detailTable, report.transactions());

        JPanel content = new JPanel(new BorderLayout());
        content.add(cards, BorderLayout.NORTH);
        content.add(FormUtils.titledTable("Detail Transaksi", detailTable), BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);
        add(FormUtils.buttonBar(
                FormUtils.button(this, "Kembali", this::dispose),
                FormUtils.primaryButton(this, "Ekspor PDF", this::exportPdf)), BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

    private void exportPdf() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("laporan-mingguan-" + report.endDate() + ".pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        reportService.exportPdf(report, file);
        FormUtils.showInfo(this, "Laporan tersimpan di:\n" + file.getAbsolutePath());
        dispose();
    }
}
