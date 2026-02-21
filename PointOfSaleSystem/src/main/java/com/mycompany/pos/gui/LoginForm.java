package com.mycompany.pos.gui;

import com.mycompany.pos.dao.UserDAO;
import com.mycompany.pos.models.User;

import javax.swing.*;
import java.awt.*;

/**
 * Login Form - Manual Coding (Tanpa Matisse)
 */
public class LoginForm extends JFrame {
    
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JLabel lblMessage;
    private final UserDAO userDAO;
    
    public LoginForm() {
        userDAO = new UserDAO();
        initialize();
    }
    
    /**
     * Setup UI manual dengan kode Java
     */
    private void initialize() {
        // Setting frame
        setTitle("Login - Sistem Kasir POS");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center screen
        setResizable(false);
        
        // Panel utama dengan padding
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5); // Spasi antar komponen
        
        // Judul
        JLabel lblTitle = new JLabel("SISTEM KASIR POS");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(new Color(51, 102, 255));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(lblTitle, gbc);
        
        // Spasi
        gbc.gridy = 1;
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)), gbc);
        
        // Label Username
        JLabel lblUsername = new JLabel("Username:");
        lblUsername.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(lblUsername, gbc);
        
        // TextField Username
        txtUsername = new JTextField(20);
        txtUsername.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1;
        gbc.gridy = 2;
        mainPanel.add(txtUsername, gbc);
        
        // Label Password
        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 3;
        mainPanel.add(lblPassword, gbc);
        
        // PasswordField
        txtPassword = new JPasswordField(20);
        txtPassword.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1;
        gbc.gridy = 3;
        mainPanel.add(txtPassword, gbc);
        
        // Label Message (error/success)
        lblMessage = new JLabel("");
        lblMessage.setFont(new Font("Arial", Font.PLAIN, 12));
        lblMessage.setForeground(Color.RED);
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(lblMessage, gbc);
        
        // Panel tombol
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        
        JButton btnLogin = new JButton("Login");
        btnLogin.setFont(new Font("Arial", Font.BOLD, 14));
        btnLogin.setPreferredSize(new Dimension(100, 35));
        btnLogin.setBackground(new Color(51, 102, 255));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.addActionListener(e -> doLogin());
        
        JButton btnCancel = new JButton("Batal");
        btnCancel.setFont(new Font("Arial", Font.PLAIN, 14));
        btnCancel.setPreferredSize(new Dimension(100, 35));
        btnCancel.addActionListener(e -> System.exit(0));
        
        buttonPanel.add(btnLogin);
        buttonPanel.add(btnCancel);
        
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 5, 5, 5);
        mainPanel.add(buttonPanel, gbc);
        
        // Add panel ke frame
        add(mainPanel);
        
        // Enter key listener
        txtPassword.addActionListener(e -> doLogin());
        txtUsername.addActionListener(e -> txtPassword.requestFocus());
    }
    
    /**
     * Proses login
     */
    private void doLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            lblMessage.setText("Username dan password harus diisi!");
            return;
        }
        
        User user = userDAO.authenticate(username, password);
        
        if (user != null) {
            JOptionPane.showMessageDialog(this,
                "Selamat datang, " + user.getFullName() + "!",
                "Login Sukses", JOptionPane.INFORMATION_MESSAGE);
            
            // Buka main form
            this.dispose();
            SwingUtilities.invokeLater(() -> {
                new MainForm(user).setVisible(true);
            });
        } else {
            lblMessage.setText("Username atau password salah!");
            txtPassword.setText("");
            txtPassword.requestFocus();
        }
    }
    
    /**
     * Main method
     * @param args
     */
    public static void main(String[] args) {
        // Set Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | IllegalAccessException | InstantiationException | UnsupportedLookAndFeelException e) {
        }
        
        SwingUtilities.invokeLater(() -> {
            new LoginForm().setVisible(true);
        });
    }
}