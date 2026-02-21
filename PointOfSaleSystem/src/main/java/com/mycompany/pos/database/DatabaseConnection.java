package com.mycompany.pos.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Kelas Singleton untuk manajemen koneksi database MySQL
 * Menggunakan JDBC Driver MySQL 8.0+
 */
public class DatabaseConnection {
    
    // ==========================================
    // KONFIGURASI DATABASE - SESUAIKAN
    // ==========================================
    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    private static final String DATABASE = "pos_system";
    private static final String USER = "root";
    private static final String PASSWORD = "123456"; // Ganti jika ada password
    
    // URL JDBC untuk MySQL 8.0+
    private static final String URL = String.format(
        "jdbc:mysql://%s:%s/%s?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true",
        HOST, PORT, DATABASE
    );
    
    // Singleton instance
    private static Connection connection = null;
    
    /**
     * Private constructor - mencegah instansiasi langsung
     */
    private DatabaseConnection() {}
    
    /**
     * Mendapatkan koneksi database (Singleton Pattern)
     * Thread-safe untuk aplikasi single-threaded (Swing)
     * @return 
     */
    public static synchronized Connection getConnection() {
        try {
            // Cek jika connection null atau sudah closed
            if (connection == null || connection.isClosed()) {
                // Load MySQL JDBC Driver (opsional untuk MySQL 8+)
                Class.forName("com.mysql.cj.jdbc.Driver");
                
                // Buat koneksi baru
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("✓ Koneksi database berhasil!");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("✗ Driver MySQL tidak ditemukan!");
            System.err.println("Pastikan dependency mysql-connector-j ada di pom.xml");
        } catch (SQLException e) {
            System.err.println("✗ Koneksi database gagal!");
            System.err.println("URL: " + URL);
            System.err.println("Error: " + e.getMessage());
        }
        return connection;
    }
    
    /**
     * Menutup koneksi database dengan aman
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
                System.out.println("✓ Koneksi database ditutup.");
            } catch (SQLException e) {
                System.err.println("✗ Error menutup koneksi: " + e.getMessage());
            }
        }
    }
    
    /**
     * Test koneksi untuk debugging
     * @return 
     */
    public static boolean testConnection() {
        try (Connection testConn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            return testConn != null && !testConn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
    
    /**
     * Getter untuk informasi koneksi (tanpa password)
     * @return 
     */
    public static String getConnectionInfo() {
        return String.format("MySQL@%s:%s/%s", HOST, PORT, DATABASE);
    }
}