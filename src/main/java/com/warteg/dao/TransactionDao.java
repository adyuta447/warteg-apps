package com.warteg.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.warteg.model.Expense;
import com.warteg.model.Income;
import com.warteg.model.Transaction;
import com.warteg.model.User;

/** Bagian: Dinda Aulia */
public class TransactionDao extends BaseDao implements Repository<Transaction> {

    private static final String SELECT_TRANSACTION = """
            SELECT t.*, p.nama, p.pin_hash
            FROM transaksi t JOIN pengguna p ON p.id_pengguna = t.id_pengguna
            """;

    public Transaction save(Transaction transaction) throws SQLException {
        String sql = """
                INSERT INTO transaksi (id_pengguna, tanggal, jenis, nominal, kategori, keterangan)
                VALUES (?, ?, ?, ?, ?, ?)""";
        try (PreparedStatement statement = connection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, transaction.getUser().getId());
            statement.setString(2, transaction.getDate().toString());
            statement.setString(3, transaction.getType());
            statement.setDouble(4, transaction.getAmount());
            statement.setString(5, transaction.getCategory());
            statement.setString(6, transaction.getNote());
            statement.executeUpdate();
            transaction.setId(generatedId(statement));
            return transaction;
        }
    }

    public Optional<Transaction> findById(int id) throws SQLException {
        return query(SELECT_TRANSACTION + " WHERE t.id_transaksi = ?", id).stream().findFirst();
    }

    public List<Transaction> findAll() throws SQLException {
        return query(SELECT_TRANSACTION + " ORDER BY t.tanggal");
    }

    public List<Transaction> findBetween(LocalDate start, LocalDate end) throws SQLException {
        return query(SELECT_TRANSACTION + " WHERE t.tanggal BETWEEN ? AND ? ORDER BY t.tanggal",
                start.toString(), end.toString());
    }

    private List<Transaction> query(String sql, Object... params) throws SQLException {
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }
            List<Transaction> transactions = new ArrayList<>();
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                transactions.add(map(rs));
            }
            return transactions;
        }
    }

    private Transaction map(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_transaksi");
        LocalDate date = LocalDate.parse(rs.getString("tanggal"));
        double amount = rs.getDouble("nominal");
        String category = rs.getString("kategori");
        String note = rs.getString("keterangan");
        User user = new User(rs.getInt("id_pengguna"), rs.getString("nama"), rs.getString("pin_hash"));

        if (Income.Type.equals(rs.getString("jenis"))) {
            return new Income(id, date, amount, category, note, user);
        }
        return new Expense(id, date, amount, category, note, user);
    }
}
