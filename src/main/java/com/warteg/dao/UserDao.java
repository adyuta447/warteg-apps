package com.warteg.dao;

import com.warteg.model.User;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Bagian: Randi Adam Arnaldi */
public class UserDao extends BaseDao implements Repository<User> {

    public User save(User user) throws SQLException {
        String sql = "INSERT INTO pengguna (nama, pin_hash) VALUES (?, ?)";
        try (PreparedStatement statement = connection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, user.getName());
            statement.setString(2, user.getPinHash());
            statement.executeUpdate();
            user.setId(generatedId(statement));
            return user;
        }
    }

    public Optional<User> findById(int id) throws SQLException {
        String sql = "SELECT * FROM pengguna WHERE id_pengguna = ?";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            statement.setInt(1, id);
            return findOne(statement);
        }
    }

    public List<User> findAll() throws SQLException {
        try (PreparedStatement statement = connection().prepareStatement("SELECT * FROM pengguna")) {
            List<User> users = new ArrayList<>();
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                users.add(map(rs));
            }
            return users;
        }
    }

    public Optional<User> findOwner() throws SQLException {
        String sql = "SELECT * FROM pengguna ORDER BY id_pengguna LIMIT 1";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            return findOne(statement);
        }
    }

    private Optional<User> findOne(PreparedStatement statement) throws SQLException {
        ResultSet rs = statement.executeQuery();
        return rs.next() ? Optional.of(map(rs)) : Optional.empty();
    }

    private User map(ResultSet rs) throws SQLException {
        return new User(rs.getInt("id_pengguna"), rs.getString("nama"), rs.getString("pin_hash"));
    }
}
