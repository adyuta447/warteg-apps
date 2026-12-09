package com.warteg.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.table.DefaultTableModel;

import com.warteg.model.Debt;
import com.warteg.model.Item;
import com.warteg.model.WeeklyReport;
import com.warteg.service.DebtService;
import com.warteg.service.ReportService;
import com.warteg.service.StockService;
import com.warteg.service.TransactionService;
import com.warteg.util.Rupiah;

/** Bagian: Rizky Awaliyah Marroh */
public class MainMenu extends JFrame {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID"));
    private static final Color SIDEBAR = new Color(0x292524);

    private final DebtService debtService;
    private final StockService stockService;
    private final ReportService reportService;

    private final JLabel incomeLabel = new JLabel();
    private final JLabel expenseLabel = new JLabel();
    private final JLabel balanceLabel = new JLabel();
    private final JLabel debtLabel = new JLabel();
    private final DefaultTableModel dueDebtTable = FormUtils.tableModel("Pelanggan", "Sisa Utang", "Jatuh Tempo");
    private final DefaultTableModel lowStockTable = FormUtils.tableModel("Barang", "Stok", "Batas Minimum");

    public MainMenu(TransactionService transactionService, DebtService debtService,
                    StockService stockService, ReportService reportService) {
        super("Dashboard - Pencatatan Warteg");
        this.debtService = debtService;
        this.stockService = stockService;
        this.reportService = reportService;

        add(sidebar(transactionService), BorderLayout.WEST);
        add(dashboard(), BorderLayout.CENTER);

        refresh();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
    }

    private JPanel sidebar(TransactionService transactionService) {
        JLabel appName = new JLabel("Warteg");
        appName.setFont(appName.getFont().deriveFont(Font.BOLD, 26f));
        appName.setForeground(Color.WHITE);
        appName.setBorder(BorderFactory.createEmptyBorder(0, 8, 16, 0));

        JPanel menu = new JPanel(new GridLayout(0, 1, 0, 8));
        menu.setOpaque(false);
        menu.add(appName);
        menu.add(menuButton("Transaksi", () -> new TransactionForm(this, transactionService)));
        menu.add(menuButton("Utang", () -> new DebtForm(this, debtService)));
        menu.add(menuButton("Stok", () -> new StockForm(this, stockService)));
        menu.add(menuButton("Laporan", () -> new ReportForm(this, reportService)));

        JButton exitButton = FormUtils.button(this, "Keluar", () -> System.exit(0));

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(SIDEBAR);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 16, 24, 16));
        sidebar.add(menu, BorderLayout.NORTH);
        sidebar.add(exitButton, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel dashboard() {
        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.add(FormUtils.statCard("Pemasukan 7 hari", incomeLabel));
        stats.add(FormUtils.statCard("Pengeluaran 7 hari", expenseLabel));
        stats.add(FormUtils.statCard("Selisih", balanceLabel));
        stats.add(FormUtils.statCard("Utang belum lunas", debtLabel));

        JPanel tables = new JPanel(new GridLayout(1, 2, 12, 0));
        tables.add(titledTable("Utang Jatuh Tempo", dueDebtTable));
        tables.add(titledTable("Stok Menipis (Daftar Belanja)", lowStockTable));

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        content.add(stats, BorderLayout.NORTH);
        content.add(tables, BorderLayout.CENTER);

        JPanel dashboard = new JPanel(new BorderLayout());
        dashboard.add(FormUtils.header("Dashboard", LocalDate.now().format(DATE_FORMAT)), BorderLayout.NORTH);
        dashboard.add(content, BorderLayout.CENTER);
        return dashboard;
    }

    private JScrollPane titledTable(String title, DefaultTableModel model) {
        JScrollPane pane = new JScrollPane(FormUtils.readOnlyTable(model));
        pane.setBorder(BorderFactory.createTitledBorder(title));
        return pane;
    }

    private JButton menuButton(String title, Supplier<JDialog> form) {
        JButton button = FormUtils.button(this, title, () -> {
            form.get().setVisible(true);
            refresh();
        });
        button.setHorizontalAlignment(JButton.LEFT);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 18f));
        return button;
    }

    private void refresh() {
        WeeklyReport report = reportService.createWeeklyReport();
        incomeLabel.setText(Rupiah.format(report.totalIncome()));
        expenseLabel.setText(Rupiah.format(report.totalExpense()));
        balanceLabel.setText(Rupiah.format(report.balance()));
        debtLabel.setText(Rupiah.format(report.totalUnpaidDebt()));

        dueDebtTable.setRowCount(0);
        for (Debt debt : debtService.getDueDebts()) {
            dueDebtTable.addRow(new Object[] {
                debt.getCustomer().getName(), Rupiah.format(debt.getRemaining()), debt.getDueDate()
            });
        }

        lowStockTable.setRowCount(0);
        for (Item item : stockService.getShoppingList()) {
            lowStockTable.addRow(new Object[] {
                item.getName(), item.getStock() + " " + item.getUnit(), item.getMinStock()
            });
        }
    }
}
