package com.mycompany.pos.gui;

import com.mycompany.pos.dao.CategoryDAO;
import com.mycompany.pos.dao.ProductDAO;
import com.mycompany.pos.models.Category;
import com.mycompany.pos.models.Product;
import com.mycompany.pos.utils.CurrencyUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * Form Manajemen Produk - Manual Coding
 */
public class ProductManagementForm extends JPanel {
    
    private ProductDAO productDAO;
    private CategoryDAO categoryDAO;
    private DefaultTableModel tableModel;
    private int selectedProductId = -1;
    
    // Form fields
    private JTextField txtBarcode, txtName, txtPurchase, txtSelling, txtStock, txtSearch;
    private JComboBox<Category> cmbCategory;
    private JTable tblProducts;
    
    public ProductManagementForm() {
        productDAO = new ProductDAO();
        categoryDAO = new CategoryDAO();
        initialize();
        loadProducts();
    }
    
    private void initialize() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // ===== PANEL ATAS (Search) =====
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Cari:"));
        txtSearch = new JTextField(20);
        topPanel.add(txtSearch);
        
        JButton btnSearch = new JButton("Cari");
        btnSearch.addActionListener(e -> searchProducts());
        topPanel.add(btnSearch);
        
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> loadProducts());
        topPanel.add(btnRefresh);
        
        add(topPanel, BorderLayout.NORTH);
        
        // ===== PANEL TENGAH (Tabel) =====
        String[] columns = {"ID", "Barcode", "Nama", "Kategori", "Harga Jual", "Stok"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblProducts = new JTable(tableModel);
        tblProducts.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblProducts.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) selectProduct();
        });
        
        add(new JScrollPane(tblProducts), BorderLayout.CENTER);
        
        // ===== PANEL BAWAH (Form Input) =====
        JPanel formPanel = new JPanel(new GridLayout(3, 4, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Data Produk"));
        
        formPanel.add(new JLabel("Barcode:"));
        txtBarcode = new JTextField();
        formPanel.add(txtBarcode);
        
        formPanel.add(new JLabel("Nama:"));
        txtName = new JTextField();
        formPanel.add(txtName);
        
        formPanel.add(new JLabel("Kategori:"));
        cmbCategory = new JComboBox<>();
        loadCategories();
        formPanel.add(cmbCategory);
        
        formPanel.add(new JLabel("Harga Beli:"));
        txtPurchase = new JTextField();
        formPanel.add(txtPurchase);
        
        formPanel.add(new JLabel("Harga Jual:"));
        txtSelling = new JTextField();
        formPanel.add(txtSelling);
        
        formPanel.add(new JLabel("Stok:"));
        txtStock = new JTextField();
        formPanel.add(txtStock);
        
        add(formPanel, BorderLayout.SOUTH);
        
        // ===== PANEL TOMBOL =====
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        JButton btnSave = new JButton("Simpan");
        btnSave.addActionListener(e -> saveProduct());
        buttonPanel.add(btnSave);
        
        JButton btnUpdate = new JButton("Update");
        btnUpdate.addActionListener(e -> updateProduct());
        buttonPanel.add(btnUpdate);
        
        JButton btnDelete = new JButton("Hapus");
        btnDelete.addActionListener(e -> deleteProduct());
        buttonPanel.add(btnDelete);
        
        JButton btnClear = new JButton("Bersihkan");
        btnClear.addActionListener(e -> clearForm());
        buttonPanel.add(btnClear);
        
        // Gabungkan form dan button
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(formPanel, BorderLayout.CENTER);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(southPanel, BorderLayout.SOUTH);
    }
    
    private void loadCategories() {
        List<Category> categories = categoryDAO.getAll();
        cmbCategory.removeAllItems();
        for (Category c : categories) {
            cmbCategory.addItem(c);
        }
    }
    
    private void loadProducts() {
        tableModel.setRowCount(0);
        List<Product> products = productDAO.getAll();
        
        for (Product p : products) {
            tableModel.addRow(new Object[]{
                p.getId(),
                p.getBarcode(),
                p.getName(),
                p.getCategoryName(),
                CurrencyUtils.formatRupiah(p.getSellingPrice()),
                p.getStock()
            });
        }
    }
    
    private void searchProducts() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            loadProducts();
            return;
        }
        
        tableModel.setRowCount(0);
        List<Product> products = productDAO.searchByName(keyword);
        
        for (Product p : products) {
            tableModel.addRow(new Object[]{
                p.getId(),
                p.getBarcode(),
                p.getName(),
                p.getCategoryName(),
                CurrencyUtils.formatRupiah(p.getSellingPrice()),
                p.getStock()
            });
        }
    }
    
    private void selectProduct() {
        int row = tblProducts.getSelectedRow();
        if (row < 0) return;
        
        selectedProductId = (int) tableModel.getValueAt(row, 0);
        String barcode = (String) tableModel.getValueAt(row, 1);
        
        Product p = productDAO.getById(selectedProductId);
        if (p == null) return;
        
        txtBarcode.setText(p.getBarcode());
        txtName.setText(p.getName());
        txtPurchase.setText(p.getPurchasePrice().toString());
        txtSelling.setText(p.getSellingPrice().toString());
        txtStock.setText(String.valueOf(p.getStock()));
        
        // Set kategori
        for (int i = 0; i < cmbCategory.getItemCount(); i++) {
            if (cmbCategory.getItemAt(i).getId() == p.getCategoryId()) {
                cmbCategory.setSelectedIndex(i);
                break;
            }
        }
    }
    
    private void saveProduct() {
        if (!validateForm()) return;
        
        Product p = new Product();
        p.setBarcode(txtBarcode.getText().trim());
        p.setName(txtName.getText().trim());
        p.setCategoryId(((Category)cmbCategory.getSelectedItem()).getId());
        p.setPurchasePrice(new BigDecimal(txtPurchase.getText().trim()));
        p.setSellingPrice(new BigDecimal(txtSelling.getText().trim()));
        p.setStock(Integer.parseInt(txtStock.getText().trim()));
        
        if (productDAO.insert(p)) {
            JOptionPane.showMessageDialog(this, "Produk disimpan!");
            clearForm();
            loadProducts();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan!");
        }
    }
    
    private void updateProduct() {
        if (selectedProductId < 0) {
            JOptionPane.showMessageDialog(this, "Pilih produk dulu!");
            return;
        }
        if (!validateForm()) return;
        
        Product p = new Product();
        p.setId(selectedProductId);
        p.setBarcode(txtBarcode.getText().trim());
        p.setName(txtName.getText().trim());
        p.setCategoryId(((Category)cmbCategory.getSelectedItem()).getId());
        p.setPurchasePrice(new BigDecimal(txtPurchase.getText().trim()));
        p.setSellingPrice(new BigDecimal(txtSelling.getText().trim()));
        p.setStock(Integer.parseInt(txtStock.getText().trim()));
        
        if (productDAO.update(p)) {
            JOptionPane.showMessageDialog(this, "Produk diupdate!");
            clearForm();
            loadProducts();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal mengupdate!");
        }
    }
    
    private void deleteProduct() {
        if (selectedProductId < 0) {
            JOptionPane.showMessageDialog(this, "Pilih produk dulu!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Yakin hapus produk ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (productDAO.delete(selectedProductId)) {
                JOptionPane.showMessageDialog(this, "Produk dihapus!");
                clearForm();
                loadProducts();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus!");
            }
        }
    }
    
    private boolean validateForm() {
        if (txtBarcode.getText().trim().isEmpty() ||
            txtName.getText().trim().isEmpty() ||
            txtPurchase.getText().trim().isEmpty() ||
            txtSelling.getText().trim().isEmpty() ||
            txtStock.getText().trim().isEmpty()) {
            
            JOptionPane.showMessageDialog(this, "Semua field harus diisi!");
            return false;
        }
        
        try {
            new BigDecimal(txtPurchase.getText().trim());
            new BigDecimal(txtSelling.getText().trim());
            Integer.parseInt(txtStock.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Format angka salah!");
            return false;
        }
        
        return true;
    }
    
    private void clearForm() {
        selectedProductId = -1;
        txtBarcode.setText("");
        txtName.setText("");
        txtPurchase.setText("");
        txtSelling.setText("");
        txtStock.setText("");
        txtSearch.setText("");
        cmbCategory.setSelectedIndex(0);
        tblProducts.clearSelection();
    }
}