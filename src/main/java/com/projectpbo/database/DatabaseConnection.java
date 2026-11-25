package com.projectpbo.database;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Pengelola koneksi database MySQL/MariaDB (LAMP di Linux Ubuntu).
 * Menggunakan Pola Singleton agar koneksi dapat digunakan kembali secara efisien.
 */
public class DatabaseConnection {
    private static final String CONFIG_FILE = "database.properties";
    private static String host = "localhost";
    private static int port = 3306;
    private static String dbName = "toko_baju_db";
    private static String username = "root";
    private static String password = ""; // Default LAMP user root tanpa password

    private static Connection connection = null;

    static {
        loadConfig();
    }

    private DatabaseConnection() {
        // Private constructor untuk Singleton
    }

    public static void loadConfig() {
        File file = new File(CONFIG_FILE);
        Properties props = new Properties();

        if (file.exists()) {
            try (FileInputStream in = new FileInputStream(file)) {
                props.load(in);
                host = props.getProperty("db.host", host);
                port = Integer.parseInt(props.getProperty("db.port", String.valueOf(port)));
                dbName = props.getProperty("db.name", dbName);
                username = props.getProperty("db.username", username);
                password = props.getProperty("db.password", password);
            } catch (Exception e) {
                System.err.println("[DatabaseConnection] Peringatan: Gagal memuat file konfigurasi: " + e.getMessage());
            }
        } else {
            // Buat file konfigurasi default agar mudah diubah oleh pengguna
            saveConfig(host, port, dbName, username, password);
        }
    }

    public static void saveConfig(String newHost, int newPort, String newDbName, String newUser, String newPass) {
        host = newHost;
        port = newPort;
        dbName = newDbName;
        username = newUser;
        password = newPass;

        Properties props = new Properties();
        props.setProperty("db.host", host);
        props.setProperty("db.port", String.valueOf(port));
        props.setProperty("db.name", dbName);
        props.setProperty("db.username", username);
        props.setProperty("db.password", password);

        try (FileOutputStream out = new FileOutputStream(CONFIG_FILE)) {
            props.store(out, "Konfigurasi Database MySQL LAMP Toko Baju");
        } catch (IOException e) {
            System.err.println("[DatabaseConnection] Gagal menyimpan file konfigurasi: " + e.getMessage());
        }
    }

    public static String getDbUrl() {
        return "jdbc:mysql://" + host + ":" + port + "/" + dbName + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    }

    public static String getServerUrl() {
        return "jdbc:mysql://" + host + ":" + port + "/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException("Driver MySQL JDBC (com.mysql.cj.jdbc.Driver) tidak ditemukan!", e);
            }
            connection = DriverManager.getConnection(getDbUrl(), username, password);
        }
        return connection;
    }

    public static Connection getServerConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL JDBC tidak ditemukan!", e);
        }
        return DriverManager.getConnection(getServerUrl(), username, password);
    }

    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException ignored) {
        }
        try {
            com.mysql.cj.jdbc.AbandonedConnectionCleanupThread.checkedShutdown();
        } catch (Throwable ignored) {
        }
    }

    // Getter untuk info konfigurasi
    public static String getHost() { return host; }
    public static int getPort() { return port; }
    public static String getDbName() { return dbName; }
    public static String getUsername() { return username; }
}
