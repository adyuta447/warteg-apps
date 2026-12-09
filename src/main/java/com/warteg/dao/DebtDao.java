package com.warteg.dao;

import com.warteg.model.Customer;
import com.warteg.model.Debt;
import com.warteg.model.DebtStatus;
import com.warteg.model.DebtorSummary;
import com.warteg.model.Payment;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Bagian: Danar Pramudya */
public class DebtDao extends BaseDao implements Repository<Debt> {

    private static final String SELECT_DEBT = """
            SELECT u.*, p.nama, p.no_hp
            FROM utang u JOIN pelanggan p ON p.id_pelanggan = u.id_pelanggan
            """;

    public Debt save(Debt debt) throws SQLException {
        String sql = """
                INSERT INTO utang (id_pelanggan, tanggal, jatuh_tempo, nominal, sisa, status, keterangan)
                VALUES (?, ?, ?, ?, ?, ?, ?)""";
        try (PreparedStatement statement = connection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, debt.getCustomer().getId());
            statement.setString(2, debt.getDate().toString());
            statement.setString(3, debt.getDueDate().toString());
            statement.setDouble(4, debt.getAmount());
            statement.setDouble(5, debt.getRemaining());
            statement.setString(6, debt.getStatus().name());
            statement.setString(7, debt.getNote());
            statement.executeUpdate();
            debt.setId(generatedId(statement));
            return debt;
        }
    }

    public Optional<Debt> findById(int id) throws SQLException {
        List<Debt> debts = query(SELECT_DEBT + " WHERE u.id_utang = ?", id);
        return debts.stream().findFirst();
    }

    public List<Debt> findAll() throws SQLException {
        return query(SELECT_DEBT + " ORDER BY u.tanggal");
    }

    public void update(Debt debt) throws SQLException {
        String sql = "UPDATE utang SET sisa = ?, status = ? WHERE id_utang = ?";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            statement.setDouble(1, debt.getRemaining());
            statement.setString(2, debt.getStatus().name());
            statement.setInt(3, debt.getId());
            statement.executeUpdate();
        }
    }

    public List<Debt> findUnpaidOldestFirst(int customerId) throws SQLException {
        return query(SELECT_DEBT + " WHERE u.id_pelanggan = ? AND u.status = 'Belum_Lunas'"
                + " ORDER BY u.tanggal, u.id_utang", customerId);
    }

    public List<Debt> findAllUnpaid() throws SQLException {
        return query(SELECT_DEBT + " WHERE u.status = 'Belum_Lunas' ORDER BY u.jatuh_tempo");
    }

    public double totalRemaining(int customerId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(sisa), 0) FROM utang WHERE status = 'Belum_Lunas' AND id_pelanggan = ?";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            statement.setInt(1, customerId);
            ResultSet rs = statement.executeQuery();
            return rs.next() ? rs.getDouble(1) : 0;
        }
    }

    public double totalRemainingAll() throws SQLException {
        String sql = "SELECT COALESCE(SUM(sisa), 0) FROM utang WHERE status = 'Belum_Lunas'";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            ResultSet rs = statement.executeQuery();
            return rs.next() ? rs.getDouble(1) : 0;
        }
    }

    public List<DebtorSummary> findDebtors() throws SQLException {
        String sql = """
                SELECT p.id_pelanggan, p.nama, p.no_hp, SUM(u.sisa) AS total
                FROM pelanggan p JOIN utang u ON u.id_pelanggan = p.id_pelanggan
                WHERE u.status = 'Belum_Lunas'
                GROUP BY p.id_pelanggan
                ORDER BY p.nama""";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            List<DebtorSummary> debtors = new ArrayList<>();
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                debtors.add(new DebtorSummary(mapCustomer(rs), rs.getDouble("total")));
            }
            return debtors;
        }
    }

    public Payment savePayment(Payment payment) throws SQLException {
        String sql = "INSERT INTO pembayaran (id_pelanggan, id_transaksi, tanggal, nominal) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, payment.getCustomer().getId());
            statement.setInt(2, payment.getTransaction().getId());
            statement.setString(3, payment.getDate().toString());
            statement.setDouble(4, payment.getAmount());
            statement.executeUpdate();
            payment.setId(generatedId(statement));
            return payment;
        }
    }

    private List<Debt> query(String sql, Object... params) throws SQLException {
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }
            List<Debt> debts = new ArrayList<>();
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                debts.add(map(rs));
            }
            return debts;
        }
    }

    private Debt map(ResultSet rs) throws SQLException {
        return new Debt(
                rs.getInt("id_utang"),
                mapCustomer(rs),
                LocalDate.parse(rs.getString("tanggal")),
                LocalDate.parse(rs.getString("jatuh_tempo")),
                rs.getDouble("nominal"),
                rs.getDouble("sisa"),
                DebtStatus.valueOf(rs.getString("status")),
                rs.getString("keterangan"));
    }

    private Customer mapCustomer(ResultSet rs) throws SQLException {
        return new Customer(rs.getInt("id_pelanggan"), rs.getString("nama"), rs.getString("no_hp"));
    }
}
