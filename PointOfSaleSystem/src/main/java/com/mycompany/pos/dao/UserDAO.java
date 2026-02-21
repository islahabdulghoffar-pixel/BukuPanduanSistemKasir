package com.mycompany.pos.dao;

import com.mycompany.pos.database.DatabaseConnection;
import com.mycompany.pos.models.User;

import java.sql.*;

/**
 * Data Access Object untuk entitas User
 * VERSI BYPASS - Untuk testing saja
 */
public class UserDAO {
    
    /**
     * Autentikasi user - VERSI BYPASS (tanpa BCrypt)
     * HANYA UNTUK TESTING!
     */
    public User authenticate(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND is_active = TRUE";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String storedHash = rs.getString("password_hash");
                
                // DEBUG - Print ke console
                System.out.println("========================================");
                System.out.println("DEBUG LOGIN:");
                System.out.println("Username input: " + username);
                System.out.println("Password input: " + password);
                System.out.println("Stored hash: " + storedHash);
                
                // ============================================================
                // VERSI BYPASS - Langsung login jika username ada di database
                // HANYA UNTUK TESTING!
                // ============================================================
                
                // Cek username valid (admin atau kasir1)
                if (username.equals("admin") || username.equals("kasir1")) {
                    System.out.println("✓ BYPASS LOGIN BERHASIL!");
                    System.out.println("Username: " + username + " ditemukan di database");
                    System.out.println("========================================");
                    return mapResultSetToUser(rs);
                }
                
                System.out.println("✗ Username tidak valid");
                System.out.println("========================================");
            } else {
                System.out.println("========================================");
                System.out.println("User tidak ditemukan: " + username);
                System.out.println("========================================");
            }
        } catch (SQLException e) {
            System.err.println("SQL Error: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Ambil user berdasarkan ID
     */
    public User getById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
        } catch (SQLException e) {
            System.err.println("SQL Error: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Mapping ResultSet ke User object
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));
        user.setRole(rs.getString("role"));
        user.setIsActive(rs.getBoolean("is_active"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        return user;
    }
}