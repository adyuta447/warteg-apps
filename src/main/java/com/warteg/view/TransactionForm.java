package com.warteg.view;

import java.awt.BorderLayout;

import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.warteg.model.Expense;
import com.warteg.model.Income;
import com.warteg.service.TransactionService;

/** Bagian: Rizky Awaliyah Marroh */
public class TransactionForm extends JDialog {

    private final TransactionService transactionService;
    private final JComboBox<String> typeBox = new JComboBox<>(new String[] {Income.Type, Expense.Type});
    private final JTextField amountField = new JTextField(15);
    private final JComboBox<String> categoryBox =
            new JComboBox<>(new String[] {"Penjualan", "Belanja", "Operasional", "Lainnya"});
    private final JTextField noteField = new JTextField(15);
    private final DefaultTableModel todayTable = FormUtils.transactionTableModel();

    public TransactionForm(JFrame owner, TransactionService transactionService) {
        super(owner, "Transaksi", true);
        this.transactionService = transactionService;
        categoryBox.setEditable(true);

        JPanel form = FormUtils.formPanel();
        FormUtils.addRow(form, "Jenis", typeBox);
        FormUtils.addRow(form, "Nominal (Rp)", amountField);
        FormUtils.addRow(form, "Kategori", categoryBox);
        FormUtils.addRow(form, "Keterangan", noteField);

        FormUtils.placeholder(amountField, "contoh: 50.000");
        FormUtils.placeholder(noteField, "contoh: makan siang 3 porsi");

        add(FormUtils.header("Transaksi", "Catat pemasukan dan pengeluaran harian"), BorderLayout.NORTH);
        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(FormUtils.buttonBar(
                FormUtils.button(this, "Kembali", this::dispose),
                FormUtils.primaryButton(this, "Simpan", this::save)), BorderLayout.SOUTH);

        JPanel content = new JPanel(new BorderLayout());
        content.add(top, BorderLayout.NORTH);
        content.add(FormUtils.titledTable("Transaksi Hari Ini", todayTable), BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);
        refresh();
        pack();
        setLocationRelativeTo(owner);
    }

    private void save() {
        double amount = FormUtils.parseAmount(amountField.getText(), "Nominal");
        String category = FormUtils.comboText(categoryBox);
        String note = noteField.getText().trim();

        if (Income.Type.equals(typeBox.getSelectedItem())) {
            transactionService.recordIncome(amount, category, note);
        } else {
            transactionService.recordExpense(amount, category, note);
        }
        FormUtils.showInfo(this, "Transaksi tersimpan");
        refresh();
    }

    private void refresh() {
        amountField.setText("");
        noteField.setText("");
        FormUtils.fillTransactions(todayTable, transactionService.getTodayTransactions());
    }
}
