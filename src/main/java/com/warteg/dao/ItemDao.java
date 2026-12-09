package com.warteg.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.warteg.model.Item;
import com.warteg.model.StockMovement;
import com.warteg.model.Transaction;

/** Bagian: Jan Agra Adyuta Harnowo */
public class ItemDao extends BaseDao implements Repository<Item> {

    public Item save(Item item) throws SQLException {
        String sql = "INSERT INTO barang (nama_barang, satuan, stok, stok_minimum) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, item.getName());
            statement.setString(2, item.getUnit());
            statement.setInt(3, item.getStock());
            statement.setInt(4, item.getMinStock());
            statement.executeUpdate();
            item.setId(generatedId(statement));
            return item;
        }
    }

    public Optional<Item> findById(int id) throws SQLException {
        String sql = "SELECT * FROM barang WHERE id_barang = ?";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            statement.setInt(1, id);
            return findOne(statement);
        }
    }

    public List<Item> findAll() throws SQLException {
        try (PreparedStatement statement = connection().prepareStatement("SELECT * FROM barang ORDER BY nama_barang")) {
            List<Item> items = new ArrayList<>();
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                items.add(map(rs));
            }
            return items;
        }
    }

    public Optional<Item> findByName(String name) throws SQLException {
        String sql = "SELECT * FROM barang WHERE nama_barang = ?";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            statement.setString(1, name.trim());
            return findOne(statement);
        }
    }

    public void updateStock(Item item) throws SQLException {
        String sql = "UPDATE barang SET stok = ? WHERE id_barang = ?";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            statement.setInt(1, item.getStock());
            statement.setInt(2, item.getId());
            statement.executeUpdate();
        }
    }

    public StockMovement saveMovement(StockMovement movement) throws SQLException {
        String sql = """
                INSERT INTO mutasi_stok (id_barang, id_transaksi, tanggal, jenis, jumlah, keterangan)
                VALUES (?, ?, ?, ?, ?, ?)""";
        try (PreparedStatement statement = connection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            Transaction transaction = movement.getTransaction();
            statement.setInt(1, movement.getItem().getId());
            statement.setObject(2, transaction == null ? null : transaction.getId());
            statement.setString(3, movement.getDate().toString());
            statement.setString(4, movement.getType().name());
            statement.setInt(5, movement.getQuantity());
            statement.setString(6, movement.getNote());
            statement.executeUpdate();
            movement.setId(generatedId(statement));
            return movement;
        }
    }

    private Optional<Item> findOne(PreparedStatement statement) throws SQLException {
        ResultSet rs = statement.executeQuery();
        return rs.next() ? Optional.of(map(rs)) : Optional.empty();
    }

    private Item map(ResultSet rs) throws SQLException {
        return new Item(rs.getInt("id_barang"), rs.getString("nama_barang"), rs.getString("satuan"),rs.getInt("stok"), rs.getInt("stok_minimum"));
    }
}
