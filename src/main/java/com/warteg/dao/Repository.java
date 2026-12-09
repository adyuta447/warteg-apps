package com.warteg.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Bagian: Randi Adam Arnaldi */
public interface Repository<T> {

    T save(T entity) throws SQLException;

    Optional<T> findById(int id) throws SQLException;

    List<T> findAll() throws SQLException;
}
