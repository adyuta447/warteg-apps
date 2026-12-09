package com.warteg.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Bagian: Randi Adam Arnaldi */
public final class DatabaseConnection {

    private static final String[] SCHEMA = {
        """
        CREATE TABLE IF NOT EXISTS pengguna (
            id_pengguna INTEGER PRIMARY KEY AUTOINCREMENT,
            nama        TEXT NOT NULL,
            pin_hash    TEXT NOT NULL
        )""",
        """
        CREATE TABLE IF NOT EXISTS pelanggan (
            id_pelanggan INTEGER PRIMARY KEY AUTOINCREMENT,
            nama         TEXT NOT NULL UNIQUE COLLATE NOCASE,
            no_hp        TEXT
        )""",
        """
        CREATE TABLE IF NOT EXISTS transaksi (
            id_transaksi INTEGER PRIMARY KEY AUTOINCREMENT,
            id_pengguna  INTEGER NOT NULL REFERENCES pengguna (id_pengguna),
            tanggal      TEXT NOT NULL,
            jenis        TEXT NOT NULL CHECK (jenis IN ('Pemasukkan', 'PENGELUARAN')),
            nominal      REAL NOT NULL CHECK (nominal > 0),
            kategori     TEXT,
            keterangan   TEXT
        )""",
        """
        CREATE TABLE IF NOT EXISTS utang (
            id_utang     INTEGER PRIMARY KEY AUTOINCREMENT,
            id_pelanggan INTEGER NOT NULL REFERENCES pelanggan (id_pelanggan),
            tanggal      TEXT NOT NULL,
            jatuh_tempo  TEXT NOT NULL,
            nominal      REAL NOT NULL CHECK (nominal > 0),
            sisa         REAL NOT NULL CHECK (sisa >= 0),
            status       TEXT NOT NULL CHECK (status IN ('Belum_Lunas', 'Lunas')),
            keterangan   TEXT
        )""",
        """
        CREATE TABLE IF NOT EXISTS pembayaran (
            id_pembayaran INTEGER PRIMARY KEY AUTOINCREMENT,
            id_pelanggan  INTEGER NOT NULL REFERENCES pelanggan (id_pelanggan),
            id_transaksi  INTEGER REFERENCES transaksi (id_transaksi),
            tanggal       TEXT NOT NULL,
            nominal       REAL NOT NULL CHECK (nominal > 0)
        )""",
        """
        CREATE TABLE IF NOT EXISTS barang (
            id_barang    INTEGER PRIMARY KEY AUTOINCREMENT,
            nama_barang  TEXT NOT NULL UNIQUE COLLATE NOCASE,
            satuan       TEXT NOT NULL,
            stok         INTEGER NOT NULL DEFAULT 0 CHECK (stok >= 0),
            stok_minimum INTEGER NOT NULL DEFAULT 0 CHECK (stok_minimum >= 0)
        )""",
        """
        CREATE TABLE IF NOT EXISTS mutasi_stok (
            id_mutasi    INTEGER PRIMARY KEY AUTOINCREMENT,
            id_barang    INTEGER NOT NULL REFERENCES barang (id_barang),
            id_transaksi INTEGER REFERENCES transaksi (id_transaksi),
            tanggal      TEXT NOT NULL,
            jenis        TEXT NOT NULL CHECK (jenis IN ('Masuk', 'Keluar')),
            jumlah       INTEGER NOT NULL CHECK (jumlah > 0),
            keterangan   TEXT
        )"""
    };

    private static DatabaseConnection instance;
    private final Connection connection;

    private DatabaseConnection() throws SQLException {
        String file = System.getProperty("warteg.db", "warteg.db");
        connection = DriverManager.getConnection("jdbc:sqlite:" + file);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            for (String sql : SCHEMA) {
                statement.execute(sql);
            }
        }
    }

    public static synchronized DatabaseConnection getInstance() throws SQLException {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    public void beginTransaction() throws SQLException {
        connection.setAutoCommit(false);
    }

    public void commit() throws SQLException {
        connection.commit();
        connection.setAutoCommit(true);
    }

    public void rollback() {
        try {
            connection.rollback();
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            System.err.println("Rollback gagal: " + e.getMessage());
        }
    }
}
