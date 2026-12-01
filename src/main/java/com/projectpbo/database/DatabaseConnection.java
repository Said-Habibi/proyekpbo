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

    /** NOTE: Private constructor untuk menerapkan pola desain Singleton agar kelas tidak dapat diinstansiasi dari luar. | Keyword: singleton constructor database */
    private DatabaseConnection() {
        // Private constructor untuk Singleton
    }

    /** NOTE: Membaca konfigurasi host, port, nama DB, username, dan password dari file database.properties; jika belum ada maka membuat file default. | Keyword: loadConfig konfigurasi properties database */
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

    /** NOTE: Memperbarui parameter koneksi di memori lalu menyimpannya secara permanen ke file database.properties. | Keyword: saveConfig simpan konfigurasi database properties */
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

    /** NOTE: Membentuk string JDBC URL lengkap menuju database toko baju (toko_baju_db) dengan timezone Asia/Jakarta. | Keyword: getDbUrl jdbc url mysql database */
    public static String getDbUrl() {
        return "jdbc:mysql://" + host + ":" + port + "/" + dbName + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    }

    /** NOTE: Membentuk string JDBC URL ke server MySQL tanpa nama database, digunakan saat membuat database baru otomatis. | Keyword: getServerUrl jdbc url server mysql */
    public static String getServerUrl() {
        return "jdbc:mysql://" + host + ":" + port + "/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    }

    /** NOTE: Mengembalikan objek Connection aktif ke database (Singleton); membuka koneksi baru via DriverManager jika belum ada atau sudah tertutup. | Keyword: getConnection koneksi jdbc singleton mysql */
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

    /** NOTE: Membuka koneksi baru ke level server MySQL (tanpa memilih database) untuk proses inisialisasi CREATE DATABASE. | Keyword: getServerConnection koneksi server mysql setup */
    public static Connection getServerConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL JDBC tidak ditemukan!", e);
        }
        return DriverManager.getConnection(getServerUrl(), username, password);
    }

    /** NOTE: Menguji apakah koneksi database MySQL/MariaDB dapat terhubung dan masih terbuka; mengembalikan true jika berhasil. | Keyword: testConnection uji cek koneksi database */
    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    /** NOTE: Menutup koneksi database yang aktif serta menghentikan thread cleanup driver MySQL saat aplikasi ditutup. | Keyword: closeConnection tutup koneksi database cleanup */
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
    /** NOTE: Mengambil alamat host database yang sedang dikonfigurasi. | Keyword: getter host database */
    public static String getHost() { return host; }
    /** NOTE: Mengambil nomor port database yang sedang dikonfigurasi. | Keyword: getter port database */
    public static int getPort() { return port; }
    /** NOTE: Mengambil nama database yang sedang dikonfigurasi. | Keyword: getter dbName nama database */
    public static String getDbName() { return dbName; }
    /** NOTE: Mengambil username database yang sedang dikonfigurasi. | Keyword: getter username database */
    public static String getUsername() { return username; }
}
