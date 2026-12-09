package com.warteg.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Bagian: Randi Adam Arnaldi */
abstract class BaseDao {

    protected Connection connection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    protected int generatedId(PreparedStatement statement) throws SQLException {
        try (ResultSet keys = statement.getGeneratedKeys()) {
            keys.next();
            return keys.getInt(1);
        }
    }
}
