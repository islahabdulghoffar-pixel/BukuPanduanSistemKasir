package com.mycompany.pos.gui;

import com.mycompany.pos.models.User;

import javax.swing.*;
import java.awt.*;

/**
 * Main Form - Manual Coding
 */
public class MainForm extends JFrame {
    
    private User currentUser;
    private JPanel contentPanel;
    
    public MainForm(User user) {
        this.currentUser = user;
        initialize();
    }
    
    private void initialize() {
        setTitle("Sistem Kasir POS - " + currentUser.getFullName());
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Layout utama
        setLayout(new BorderLayout());
        
        // ===== HEADER =====
        JPanel headerPanel = createHeader();
        add(headerPanel, BorderLayout.NORTH);
        
        // ===== MENU KIRI =====
        JPanel menuPanel = createMenu();
        add(menuPanel, BorderLayout.WEST);
        
        // ===== CONTENT AREA =====
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(contentPanel, BorderLayout.CENTER);
        
        // Default: tampilkan transaksi
        showTransaction();
    }
    
    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(51, 102, 255));
        panel.setPreferredSize(new Dimension(0, 60));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        
        JLabel lblWelcome = new JLabel("Selamat Datang, " + 
            currentUser.getFullName() + " (" + currentUser.getRole().toUpperCase() + ")");
        lblWelcome.setFont(new Font("Arial", Font.BOLD, 16));
        lblWelcome.setForeground(Color.WHITE);
        
        JButton btnLogout = new JButton("Logout");
        btnLogout.setFont(new Font("Arial", Font.PLAIN, 12));
        btnLogout.addActionListener(e -> doLogout());
        
        panel.add(lblWelcome, BorderLayout.WEST);
        panel.add(btnLogout, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createMenu() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(240, 240, 240));
        panel.setPreferredSize(new Dimension(200, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Menu Transaksi (untuk semua role)
        addMenuButton(panel, "📊 Transaksi", e -> showTransaction());
        
        // Menu khusus Admin
        if (currentUser.isAdmin()) {
            addMenuButton(panel, "📦 Produk", e -> showProduct());
            addMenuButton(panel, "📁 Kategori", e -> showCategory());
            addMenuButton(panel, "👥 Pengguna", e -> showUsers());
            addMenuButton(panel, "📈 Laporan", e -> showReports());
        }
        
        return panel;
    }
    
    private void addMenuButton(JPanel panel, String text, java.awt.event.ActionListener action) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setFont(new Font("Arial", Font.PLAIN, 14));
        btn.setBackground(Color.WHITE);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(action);
        
        panel.add(btn);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
    }
    
    // ===== NAVIGASI =====
    private void showTransaction() {
        setContent(new TransactionForm(currentUser));
    }
    
    private void showProduct() {
        setContent(new ProductManagementForm());
    }
    
    private void showCategory() {
        JOptionPane.showMessageDialog(this, "Form Kategori - Belum implementasi");
    }
    
    private void showUsers() {
        JOptionPane.showMessageDialog(this, "Form Pengguna - Belum implementasi");
    }
    
    private void showReports() {
        JOptionPane.showMessageDialog(this, "Form Laporan - Belum implementasi");
    }
    
    private void setContent(JPanel panel) {
        contentPanel.removeAll();
        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void doLogout() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Yakin ingin logout?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            this.dispose();
            new LoginForm().setVisible(true);
        }
    }
}