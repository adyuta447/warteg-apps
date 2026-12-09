package com.warteg.dao;

import com.warteg.model.Customer;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Bagian: Danar Pramudya */
public class CustomerDao extends BaseDao implements Repository<Customer> {

    public Customer save(Customer customer) throws SQLException {
        String sql = "INSERT INTO pelanggan (nama, no_hp) VALUES (?, ?)";
        try (PreparedStatement statement = connection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, customer.getName());
            statement.setString(2, customer.getPhone());
            statement.executeUpdate();
            customer.setId(generatedId(statement));
            return customer;
        }
    }

    public Optional<Customer> findById(int id) throws SQLException {
        String sql = "SELECT * FROM pelanggan WHERE id_pelanggan = ?";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            statement.setInt(1, id);
            return findOne(statement);
        }
    }

    public List<Customer> findAll() throws SQLException {
        try (PreparedStatement statement = connection().prepareStatement("SELECT * FROM pelanggan ORDER BY nama")) {
            List<Customer> customers = new ArrayList<>();
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                customers.add(map(rs));
            }
            return customers;
        }
    }

    public Optional<Customer> findByName(String name) throws SQLException {
        String sql = "SELECT * FROM pelanggan WHERE nama = ?";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            statement.setString(1, name.trim());
            return findOne(statement);
        }
    }

    private Optional<Customer> findOne(PreparedStatement statement) throws SQLException {
        ResultSet rs = statement.executeQuery();
        return rs.next() ? Optional.of(map(rs)) : Optional.empty();
    }

    private Customer map(ResultSet rs) throws SQLException {
        return new Customer(rs.getInt("id_pelanggan"), rs.getString("nama"), rs.getString("no_hp"));
    }
}
