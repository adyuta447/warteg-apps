package com.warteg.view;

import com.warteg.model.Debt;
import com.warteg.service.DebtService;
import com.warteg.service.LoginService;
import com.warteg.util.Rupiah;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.table.DefaultTableModel;

/** Bagian: Rizky Awaliyah Marroh */
public class LoginForm extends JFrame {

    private final LoginService loginService;
    private final DebtService debtService;
    private final MainMenu mainMenu;
    private final JPasswordField pinField = new JPasswordField(10);

    public LoginForm(LoginService loginService, DebtService debtService, MainMenu mainMenu) {
        super("Login - Pencatatan Warteg");
        this.loginService = loginService;
        this.debtService = debtService;
        this.mainMenu = mainMenu;

        pinField.setFont(pinField.getFont().deriveFont(24f));
        pinField.setHorizontalAlignment(JPasswordField.CENTER);
        FormUtils.placeholder(pinField, "PIN");
        JButton loginButton = FormUtils.primaryButton(this, "Masuk", this::login);

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 12));
        form.setBorder(BorderFactory.createEmptyBorder(24, 40, 28, 40));
        form.add(new JLabel("Masukkan PIN pemilik", JLabel.CENTER));
        form.add(pinField);
        form.add(loginButton);

        add(FormUtils.header("Pencatatan Warteg", "Catat utang, transaksi, dan stok dengan mudah"), BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        getRootPane().setDefaultButton(loginButton);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void login() {
        String pin = new String(pinField.getPassword());
        if (!loginService.login(pin)) {
            pinField.setText("");
            FormUtils.showError(this, "PIN salah");
            return;
        }
        dispose();
        showDueDebts();
        mainMenu.setVisible(true);
    }

    private void showDueDebts() {
        List<Debt> dueDebts = debtService.getDueDebts();
        if (dueDebts.isEmpty()) {
            return;
        }
        DefaultTableModel model = FormUtils.tableModel("Pelanggan", "Sisa Utang", "Jatuh Tempo");
        for (Debt debt : dueDebts) {
            model.addRow(new Object[] {
                debt.getCustomer().getName(), Rupiah.format(debt.getRemaining()), debt.getDueDate()
            });
        }
        JScrollPane scrollPane = new JScrollPane(FormUtils.readOnlyTable(model));
        scrollPane.setPreferredSize(new Dimension(500, 200));
        JOptionPane.showMessageDialog(null, scrollPane, "Utang Jatuh Tempo", JOptionPane.WARNING_MESSAGE);
    }
}
