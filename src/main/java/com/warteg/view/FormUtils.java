package com.warteg.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;

import com.formdev.flatlaf.FlatClientProperties;
import com.warteg.exception.AppException;
import com.warteg.model.Transaction;
import com.warteg.util.Rupiah;

/** Bagian: Rizky Awaliyah Marroh */
final class FormUtils {

    static final Color ACCENT = new Color(0xC2410C);
    static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID"));
    private static final Color CARD_BORDER = new Color(0xE7E5E4);

    private FormUtils() {
    }

    static JButton button(Component parent, String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(event -> {
            try {
                action.run();
            } catch (AppException e) {
                showError(parent, e.getMessage());
            }
        });
        return button;
    }

    static JButton primaryButton(Component parent, String text, Runnable action) {
        JButton button = button(parent, text, action);
        button.setBackground(ACCENT);
        button.setForeground(Color.WHITE);
        button.setFont(button.getFont().deriveFont(Font.BOLD));
        return button;
    }

    static JPanel header(String title, String subtitle) {
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 24f));
        titleLabel.setForeground(Color.WHITE);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setForeground(new Color(0xFFEDD5));

        JLabel dateLabel = new JLabel(LocalDate.now().format(DATE_FORMAT));
        dateLabel.setForeground(Color.WHITE);

        JPanel titles = new JPanel(new GridLayout(0, 1, 0, 2));
        titles.setOpaque(false);
        titles.add(titleLabel);
        titles.add(subtitleLabel);

        JPanel panel = new JPanel(new BorderLayout(24, 0));
        panel.setBackground(ACCENT);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        panel.add(titles, BorderLayout.CENTER);
        panel.add(dateLabel, BorderLayout.EAST);
        return panel;
    }

    static JPanel statCard(String title, JLabel value) {
        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(Color.GRAY);
        value.setFont(value.getFont().deriveFont(Font.BOLD, 20f));

        JPanel card = new JPanel(new GridLayout(0, 1, 0, 4));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(CARD_BORDER, 1, true), BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        card.add(titleLabel);
        card.add(value);
        return card;
    }

    static JPanel formPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));
        return panel;
    }

    static void addRow(JPanel panel, String label, Component input) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridy = panel.getComponentCount() / 2;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(6, 0, 6, 16);
        panel.add(new JLabel(label), constraints);

        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(6, 0, 6, 0);
        panel.add(input, constraints);
    }

    static JPanel buttonBar(Component... buttons) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 20, 16, 20));
        for (Component button : buttons) {
            panel.add(button);
        }
        return panel;
    }

    static <T extends JComponent> T placeholder(T input, String text) {
        input.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, text);
        return input;
    }

    static DefaultTableModel tableModel(String... columns) {
        return new DefaultTableModel(columns, 0);
    }

    static DefaultTableModel transactionTableModel() {
        return tableModel("Tanggal", "Jenis", "Kategori", "Keterangan", "Nominal");
    }

    static void fillTransactions(DefaultTableModel model, List<Transaction> transactions) {
        model.setRowCount(0);
        for (Transaction transaction : transactions) {
            model.addRow(new Object[] {
                transaction.getDate(), transaction.getType(), transaction.getCategory(),
                transaction.getNote(), Rupiah.format(transaction.getAmount())
            });
        }
    }

    static JScrollPane titledTable(String title, DefaultTableModel model) {
        JScrollPane pane = new JScrollPane(readOnlyTable(model));
        pane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 20, 20, 20), BorderFactory.createTitledBorder(title)));
        pane.setPreferredSize(new Dimension(900, 260));
        return pane;
    }

    static JTable readOnlyTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setDefaultEditor(Object.class, null);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD));
        return table;
    }

    static double parseAmount(String text, String fieldName) {
        try {
            return Double.parseDouble(text.trim().replace(".", ""));
        } catch (NumberFormatException e) {
            throw new AppException(fieldName + " harus berupa angka");
        }
    }

    static int parseInt(String text, String fieldName) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new AppException(fieldName + " harus berupa angka bulat");
        }
    }

    static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new AppException("Format tanggal harus YYYY-MM-DD, contoh: " + LocalDate.now());
        }
    }

    static String comboText(JComboBox<String> comboBox) {
        Object text = comboBox.isEditable() ? comboBox.getEditor().getItem() : comboBox.getSelectedItem();
        return text == null ? "" : text.toString().trim();
    }

    static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    static void showWarning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }
}
