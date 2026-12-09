package com.warteg.view;

import com.warteg.model.Customer;
import com.warteg.model.DebtorSummary;
import com.warteg.model.PaymentResult;
import com.warteg.service.DebtService;
import com.warteg.util.Rupiah;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Bagian: Rizky Awaliyah Marroh */
public class DebtForm extends JDialog {

    private final DebtService debtService;
    private final JComboBox<String> customerBox = new JComboBox<>();
    private final JTextField phoneField = new JTextField(15);
    private final JTextField amountField = new JTextField(15);
    private final JTextField dueDateField = new JTextField(15);
    private final JTextField noteField = new JTextField(15);
    private final DefaultTableModel debtorTable = FormUtils.tableModel("Pelanggan", "No HP", "Total Sisa Utang");

    public DebtForm(JFrame owner, DebtService debtService) {
        super(owner, "Utang Pelanggan", true);
        this.debtService = debtService;
        customerBox.setEditable(true);

        JPanel form = FormUtils.formPanel();
        FormUtils.addRow(form, "Nama Pelanggan", customerBox);
        FormUtils.addRow(form, "No HP (pelanggan baru)", phoneField);
        FormUtils.addRow(form, "Nominal (Rp)", amountField);
        FormUtils.addRow(form, "Jatuh Tempo (YYYY-MM-DD)", dueDateField);
        FormUtils.addRow(form, "Keterangan", noteField);

        FormUtils.placeholder(phoneField, "boleh dikosongkan");
        FormUtils.placeholder(amountField, "contoh: 25.000");
        FormUtils.placeholder(noteField, "contoh: makan siang");

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(FormUtils.buttonBar(
                FormUtils.button(this, "Kembali", this::dispose),
                FormUtils.button(this, "Catat Pembayaran", this::payDebt),
                FormUtils.primaryButton(this, "Catat Utang", this::recordDebt)), BorderLayout.SOUTH);

        JScrollPane tablePane = new JScrollPane(FormUtils.readOnlyTable(debtorTable));
        tablePane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 20, 20, 20), BorderFactory.createTitledBorder("Daftar Utang")));
        tablePane.setPreferredSize(new Dimension(640, 240));

        JPanel content = new JPanel(new BorderLayout());
        content.add(top, BorderLayout.NORTH);
        content.add(tablePane, BorderLayout.CENTER);

        add(FormUtils.header("Utang Pelanggan", "Pilih pelanggan lama atau ketik nama pelanggan baru"), BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        refresh();
        pack();
        setLocationRelativeTo(owner);
    }

    private void recordDebt() {
        String name = FormUtils.comboText(customerBox);
        double total = debtService.recordDebt(
                name,
                phoneField.getText().trim(),
                FormUtils.parseAmount(amountField.getText(), "Nominal"),
                FormUtils.parseDate(dueDateField.getText()),
                noteField.getText().trim());
        FormUtils.showInfo(this, "Utang tersimpan.\nTotal sisa utang " + name + ": " + Rupiah.format(total));
        refresh();
    }

    private void payDebt() {
        String name = FormUtils.comboText(customerBox);
        PaymentResult result = debtService.payDebt(name, FormUtils.parseAmount(amountField.getText(), "Nominal"));

        String message = "Pembayaran tersimpan.\nSisa utang " + name + ": " + Rupiah.format(result.remainingDebt());
        if (result.change() > 0) {
            message += "\nKembalian: " + Rupiah.format(result.change());
        }
        FormUtils.showInfo(this, message);
        refresh();
    }

    private void refresh() {
        customerBox.removeAllItems();
        for (Customer customer : debtService.getCustomers()) {
            customerBox.addItem(customer.getName());
        }
        customerBox.setSelectedItem("");
        phoneField.setText("");
        amountField.setText("");
        dueDateField.setText(LocalDate.now().plusDays(7).toString());
        noteField.setText("");

        debtorTable.setRowCount(0);
        for (DebtorSummary debtor : debtService.getDebtors()) {
            Customer customer = debtor.customer();
            debtorTable.addRow(new Object[] {
                customer.getName(), customer.getPhone(), Rupiah.format(debtor.totalRemaining())
            });
        }
    }
}
