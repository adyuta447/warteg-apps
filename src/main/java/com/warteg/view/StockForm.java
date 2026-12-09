package com.warteg.view;

import java.awt.BorderLayout;
import java.awt.Dimension;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.warteg.model.Item;
import com.warteg.model.MovementType;
import com.warteg.service.StockService;

/** Bagian: Rizky Awaliyah Marroh */
public class StockForm extends JDialog {

    private final StockService stockService;
    private final JComboBox<String> itemBox = new JComboBox<>();
    private final JComboBox<MovementType> typeBox = new JComboBox<>(MovementType.values());
    private final JTextField quantityField = new JTextField(15);
    private final JTextField priceField = new JTextField(15);
    private final DefaultTableModel stockTable = FormUtils.tableModel("Barang", "Satuan", "Stok", "Batas Minimum", "Status");

    public StockForm(JFrame owner, StockService stockService) {
        super(owner, "Stok Barang", true);
        this.stockService = stockService;

        JPanel itemRow = new JPanel(new BorderLayout(8, 0));
        itemRow.add(itemBox, BorderLayout.CENTER);
        itemRow.add(FormUtils.button(this, "+ Barang Baru", this::addNewItem), BorderLayout.EAST);

        JPanel form = FormUtils.formPanel();
        FormUtils.addRow(form, "Barang", itemRow);
        FormUtils.addRow(form, "Jenis Mutasi", typeBox);
        FormUtils.addRow(form, "Jumlah", FormUtils.placeholder(quantityField, "contoh: 5"));
        FormUtils.addRow(form, "Harga Beli (Rp)", FormUtils.placeholder(priceField, "isi 0 jika tidak membeli"));
        typeBox.addActionListener(event -> priceField.setEnabled(typeBox.getSelectedItem() == MovementType.Masuk));

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(FormUtils.buttonBar(
                FormUtils.button(this, "Kembali", this::dispose),
                FormUtils.primaryButton(this, "Simpan", this::save)), BorderLayout.SOUTH);

        JTable table = FormUtils.readOnlyTable(stockTable);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (table.getSelectedRow() >= 0) {
                itemBox.setSelectedItem(stockTable.getValueAt(table.getSelectedRow(), 0));
            }
        });
        JScrollPane stockPane = new JScrollPane(table);
        stockPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 20, 20, 20), BorderFactory.createTitledBorder("Daftar Barang")));
        stockPane.setPreferredSize(new Dimension(720, 260));

        JPanel content = new JPanel(new BorderLayout());
        content.add(top, BorderLayout.NORTH);
        content.add(stockPane, BorderLayout.CENTER);

        add(FormUtils.header("Stok Barang", "Pilih barang dari daftar, atau tambah barang baru"), BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        refresh();
        pack();
        setLocationRelativeTo(owner);
    }

    private void save() {
        String name = FormUtils.comboText(itemBox);
        if (name.isEmpty()) {
            FormUtils.showWarning(this, "Pilih barang dulu, atau klik \"+ Barang Baru\"");
            return;
        }
        MovementType type = (MovementType) typeBox.getSelectedItem();
        double price = type == MovementType.Masuk ? optionalAmount(priceField) : 0;
        Item item = stockService.manageStock(name, type,
                FormUtils.parseInt(quantityField.getText(), "Jumlah"), price, "", 0);
        showResult(item);
    }

    private void addNewItem() {
        JTextField nameField = FormUtils.placeholder(new JTextField(15), "contoh: Tempe");
        JTextField unitField = FormUtils.placeholder(new JTextField(15), "contoh: papan, kg, butir");
        JTextField minStockField = FormUtils.placeholder(new JTextField(15), "contoh: 3");
        JTextField quantity = FormUtils.placeholder(new JTextField(15), "contoh: 10");
        JTextField price = FormUtils.placeholder(new JTextField(15), "isi 0 jika tidak membeli");

        JPanel form = FormUtils.formPanel();
        FormUtils.addRow(form, "Nama Barang", nameField);
        FormUtils.addRow(form, "Satuan", unitField);
        FormUtils.addRow(form, "Batas Minimum", minStockField);
        FormUtils.addRow(form, "Jumlah Masuk", quantity);
        FormUtils.addRow(form, "Harga Beli (Rp)", price);

        int choice = JOptionPane.showConfirmDialog(this, form, "Tambah Barang Baru",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        Item item = stockService.manageStock(nameField.getText().trim(), MovementType.Masuk,
                FormUtils.parseInt(quantity.getText(), "Jumlah masuk"),
                optionalAmount(price),
                unitField.getText(),
                FormUtils.parseInt(minStockField.getText(), "Batas minimum"));
        showResult(item);
    }

    private double optionalAmount(JTextField field) {
        return field.getText().isBlank() ? 0 : FormUtils.parseAmount(field.getText(), "Harga beli");
    }

    private void showResult(Item item) {
        if (item.isLowStock()) {
            FormUtils.showWarning(this, "Stok " + item.getName() + " menipis, masuk ke daftar belanja");
        } else {
            FormUtils.showInfo(this, "Stok " + item.getName() + " sekarang " + item.getStock() + " " + item.getUnit());
        }
        refresh();
        itemBox.setSelectedItem(item.getName());
    }

    private void refresh() {
        itemBox.removeAllItems();
        stockTable.setRowCount(0);
        for (Item item : stockService.getItems()) {
            itemBox.addItem(item.getName());
            stockTable.addRow(new Object[] {
                item.getName(), item.getUnit(), item.getStock(), item.getMinStock(),
                item.isLowStock() ? "Menipis" : "Aman"
            });
        }
        itemBox.setSelectedIndex(-1);
        typeBox.setSelectedItem(MovementType.Masuk);
        quantityField.setText("");
        priceField.setText("");
    }
}
