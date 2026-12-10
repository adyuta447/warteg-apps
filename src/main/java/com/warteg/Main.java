package com.warteg;

import java.awt.Font;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.warteg.dao.CustomerDao;
import com.warteg.dao.DatabaseConnection;
import com.warteg.dao.DebtDao;
import com.warteg.dao.ItemDao;
import com.warteg.dao.TransactionDao;
import com.warteg.dao.UserDao;
import com.warteg.service.DebtService;
import com.warteg.service.LoginService;
import com.warteg.service.ReportService;
import com.warteg.service.StockService;
import com.warteg.service.TransactionService;
import com.warteg.view.LoginForm;
import com.warteg.view.MainMenu;

/** Bagian: Randi Adam Arnaldi */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::start);
    }

    private static void start() {
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> showUnexpectedError(error));
        FlatLaf.setGlobalExtraDefaults(Map.of("@accentColor", "#C2410C"));
        FlatLightLaf.setup();
        UIManager.put("Component.arc", 12);
        UIManager.put("Button.arc", 12);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("Table.rowHeight", 32);
        UIManager.put("Table.showHorizontalLines", true);
        useLargeFont(16);

        try {
            DatabaseConnection.getInstance();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Database tidak bisa dibuka: " + e.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
            return;
        }

        TransactionDao transactionDao = new TransactionDao();
        DebtDao debtDao = new DebtDao();

        LoginService loginService = new LoginService(new UserDao());
        TransactionService transactionService = new TransactionService(transactionDao, loginService);
        DebtService debtService = new DebtService(new CustomerDao(), debtDao, transactionService);
        StockService stockService = new StockService(new ItemDao(), transactionService);
        ReportService reportService = new ReportService(transactionDao, debtDao);

        MainMenu mainMenu = new MainMenu(transactionService, debtService, stockService, reportService);
        new LoginForm(loginService, debtService, mainMenu).setVisible(true);
    }

    private static void showUnexpectedError(Throwable error) {
        error.printStackTrace();
        JOptionPane.showMessageDialog(null, "Terjadi kesalahan: " + error.getMessage(),
                "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    private static void useLargeFont(int size) {
        for (Object key : List.copyOf(UIManager.getLookAndFeelDefaults().keySet())) {
            if (UIManager.get(key) instanceof Font font) {
                UIManager.put(key, font.deriveFont((float) size));
            }
        }
    }
}
