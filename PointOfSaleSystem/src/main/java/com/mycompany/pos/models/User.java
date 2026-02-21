package com.mycompany.pos.models;

import java.sql.Timestamp;

/**
 * Model untuk entitas Pengguna/User
 * Mendukung role-based access control (RBAC)
 */
public class User {
    private int id;
    private String username;
    private String passwordHash;
    private String fullName;
    private String role; // "admin" atau "cashier"
    private boolean isActive;
    private Timestamp createdAt;
    
    public User() {}
    
    /**
     * Cek apakah user adalah admin
     * @return 
     */
    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(role);
    }
    
    /**
     * Cek apakah user adalah kasir
     * @return 
     */
    public boolean isCashier() {
        return "cashier".equalsIgnoreCase(role);
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    
    public boolean isIsActive() { return isActive; }
    public void setIsActive(boolean isActive) { this.isActive = isActive; }
    
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}