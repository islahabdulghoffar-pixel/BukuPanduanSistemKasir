package com.mycompany.pos.gui;

import com.mycompany.pos.dao.ProductDAO;
import com.mycompany.pos.dao.TransactionDAO;
import com.mycompany.pos.models.*;
import com.mycompany.pos.utils.CurrencyUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Form Transaksi POS - Manual Coding
 */
public class TransactionForm extends JPanel {
    
    private final ProductDAO productDAO;
    private final TransactionDAO transactionDAO;
    private final User currentUser;
    
    private final List<TransactionDetail> cartItems;
    private Transaction currentTransaction;
    
    // Komponen UI
    private JTextField txtBarcode;
    private JTable tblCart;
    private JLabel lblSubtotal, lblTax, lblGrandTotal, lblChange;
    private JTextField txtDiscount, txtAmountPaid;
    private JComboBox<String> cmbPayment;
    
    public TransactionForm(User user) {
        this.currentUser = user;
        this.cartItems = new ArrayList<>();
        this.currentTransaction = new Transaction();
        
        productDAO = new ProductDAO();
        transactionDAO = new TransactionDAO();
        
        initialize();
    }
    
    private void initialize() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // ===== PANEL ATAS (Barcode) =====
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Barcode:"));
        
        txtBarcode = new JTextField(20);
        txtBarcode.setFont(new Font("Arial", Font.PLAIN, 14));
        txtBarcode.addActionListener(e -> addProduct());
        topPanel.add(txtBarcode);
        
        JButton btnAdd = new JButton("Tambah");
        btnAdd.addActionListener(e -> addProduct());
        topPanel.add(btnAdd);
        
        add(topPanel, BorderLayout.NORTH);
        
        // ===== PANEL TENGAH (Tabel) =====
        String[] columns = {"No", "Barcode", "Nama", "Qty", "Harga", "Subtotal"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblCart = new JTable(model);
        tblCart.setFont(new Font("Arial", Font.PLAIN, 12));
        tblCart.setRowHeight(25);
        
        JScrollPane scrollPane = new JScrollPane(tblCart);
        add(scrollPane, BorderLayout.CENTER);
        
        // ===== PANEL KANAN (Total) =====
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        rightPanel.setPreferredSize(new Dimension(250, 0));
        
        // Subtotal
        rightPanel.add(createLabelPanel("Subtotal:", lblSubtotal = new JLabel("Rp 0")));
        
        // Diskon
        JPanel discPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        discPanel.add(new JLabel("Diskon:"));
        txtDiscount = new JTextField(10);
        txtDiscount.addActionListener(e -> calculateTotals());
        discPanel.add(txtDiscount);
        rightPanel.add(discPanel);
        
        // PPN
        rightPanel.add(createLabelPanel("PPN (11%):", lblTax = new JLabel("Rp 0")));
        
        // Garis pemisah
        rightPanel.add(new JSeparator());
        rightPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // Grand Total
        lblGrandTotal = new JLabel("Rp 0");
        lblGrandTotal.setFont(new Font("Arial", Font.BOLD, 24));
        lblGrandTotal.setForeground(new Color(51, 102, 255));
        rightPanel.add(createLabelPanel("TOTAL:", lblGrandTotal));
        
        rightPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Pembayaran
        JPanel payPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        payPanel.add(new JLabel("Bayar:"));
        txtAmountPaid = new JTextField(10);
        txtAmountPaid.addActionListener(e -> calculateChange());
        payPanel.add(txtAmountPaid);
        rightPanel.add(payPanel);
        
        // Kembalian
        lblChange = new JLabel("Rp 0");
        lblChange.setFont(new Font("Arial", Font.BOLD, 16));
        lblChange.setForeground(new Color(0, 128, 0));
        rightPanel.add(createLabelPanel("Kembali:", lblChange));
        
        // Metode pembayaran
        JPanel methodPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        methodPanel.add(new JLabel("Metode:"));
        cmbPayment = new JComboBox<>(new String[]{"Tunai", "Debit", "QRIS", "Kredit"});
        methodPanel.add(cmbPayment);
        rightPanel.add(methodPanel);
        
        rightPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Tombol Proses
        JButton btnProcess = new JButton("PROSES TRANSAKSI");
        btnProcess.setFont(new Font("Arial", Font.BOLD, 14));
        btnProcess.setBackground(new Color(0, 153, 51));
        btnProcess.setForeground(Color.WHITE);
        btnProcess.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        btnProcess.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnProcess.addActionListener(e -> processTransaction());
        rightPanel.add(btnProcess);
        
        // Tombol Batal
        JButton btnClear = new JButton("Batal");
        btnClear.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnClear.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnClear.addActionListener(e -> clearCart());
        rightPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        rightPanel.add(btnClear);
        
        add(rightPanel, BorderLayout.EAST);
    }
    
    private JPanel createLabelPanel(String labelText, JLabel valueLabel) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel(labelText), BorderLayout.WEST);
        panel.add(valueLabel, BorderLayout.EAST);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        return panel;
    }
    
    // ===== METHOD BISNIS =====
    private void addProduct() {
        String barcode = txtBarcode.getText().trim();
        if (barcode.isEmpty()) return;
        
        Product product = productDAO.getByBarcode(barcode);
        
        if (product == null) {
            JOptionPane.showMessageDialog(this, "Produk tidak ditemukan!");
            txtBarcode.setText("");
            return;
        }
        
        if (product.getStock() <= 0) {
            JOptionPane.showMessageDialog(this, "Stok habis!");
            return;
        }
        
        // Cek jika sudah ada di cart
        for (TransactionDetail d : cartItems) {
            if (d.getProductId() == product.getId()) {
                if (d.getQuantity() >= product.getStock()) {
                    JOptionPane.showMessageDialog(this, "Stok tidak cukup!");
                    return;
                }
                d.setQuantity(d.getQuantity() + 1);
                refreshTable();
                calculateTotals();
                txtBarcode.setText("");
                return;
            }
        }
        
        // Item baru
        TransactionDetail detail = new TransactionDetail();
        detail.setProductId(product.getId());
        detail.setProductName(product.getName());
        detail.setBarcode(product.getBarcode());
        detail.setQuantity(1);
        detail.setUnitPrice(product.getSellingPrice());
        detail.calculateSubtotal();
        
        cartItems.add(detail);
        refreshTable();
        calculateTotals();
        txtBarcode.setText("");
        txtBarcode.requestFocus();
    }
    
    private void refreshTable() {
        DefaultTableModel model = (DefaultTableModel) tblCart.getModel();
        model.setRowCount(0);
        
        int no = 1;
        for (TransactionDetail d : cartItems) {
            model.addRow(new Object[]{
                no++,
                d.getBarcode(),
                d.getProductName(),
                d.getQuantity(),
                CurrencyUtils.formatRupiah(d.getUnitPrice()),
                CurrencyUtils.formatRupiah(d.getSubtotal())
            });
        }
    }
    
    /**
 * Hitung ulang total transaksi
 */
private void calculateTotals() {
    // 1. Hitung subtotal dari cart items
    BigDecimal subtotal = BigDecimal.ZERO;
    for (TransactionDetail d : cartItems) {
        subtotal = subtotal.add(d.getSubtotal());
    }
    currentTransaction.setSubtotal(subtotal);
    
    // 2. Parse diskon (bersihkan dari karakter non-digit)
    BigDecimal discount = BigDecimal.ZERO;
    try {
        String discText = txtDiscount.getText().replaceAll("[^0-9]", "");
        if (!discText.isEmpty()) {
            discount = new BigDecimal(discText);
        }
    } catch (Exception e) {
        discount = BigDecimal.ZERO;
    }
    currentTransaction.setDiscountAmount(discount);
    
    // 3. Hitung PPN (11% dari subtotal - diskon)
    BigDecimal taxableAmount = subtotal.subtract(discount);
    if (taxableAmount.compareTo(BigDecimal.ZERO) < 0) {
        taxableAmount = BigDecimal.ZERO; // Diskon tidak boleh melebihi subtotal
    }
    
    BigDecimal tax = taxableAmount
            .multiply(new BigDecimal("11"))
            .divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
    currentTransaction.setTaxAmount(tax);
    
    // 4. Hitung grand total
    BigDecimal grandTotal = taxableAmount.add(tax);
    currentTransaction.setGrandTotal(grandTotal);
    
    // 5. Update UI
    lblSubtotal.setText(CurrencyUtils.formatRupiah(subtotal));
    lblTax.setText(CurrencyUtils.formatRupiah(tax));
    lblGrandTotal.setText(CurrencyUtils.formatRupiah(grandTotal));
    
    // 6. Hitung kembalian
    calculateChange();
}

/**
 * Hitung kembalian
 */
private void calculateChange() {
    try {
        // Parse jumlah bayar
        String paidText = txtAmountPaid.getText().replaceAll("[^0-9]", "");
        BigDecimal paid = BigDecimal.ZERO;
        
        if (!paidText.isEmpty()) {
            paid = new BigDecimal(paidText);
        }
        
        currentTransaction.setAmountPaid(paid);
        
        // Hitung kembalian
        BigDecimal change = paid.subtract(currentTransaction.getGrandTotal());
        currentTransaction.setChangeAmount(change);
        
        // Update UI
        lblChange.setText(CurrencyUtils.formatRupiah(change));
        
        // Warna: merah jika kurang, hijau jika cukup/lebih
        if (change.compareTo(BigDecimal.ZERO) < 0) {
            lblChange.setForeground(Color.RED);
        } else {
            lblChange.setForeground(new Color(0, 128, 0)); // Hijau
        }
        
    } catch (Exception e) {
        lblChange.setText("Rp 0");
        lblChange.setForeground(Color.BLACK);
    }
}
    
    private void processTransaction() {
        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang kosong!");
            return;
        }
        
        if (currentTransaction.getAmountPaid().compareTo(currentTransaction.getGrandTotal()) < 0) {
            JOptionPane.showMessageDialog(this, "Pembayaran kurang!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Proses transaksi " + CurrencyUtils.formatRupiah(currentTransaction.getGrandTotal()) + "?",
            "Konfirmasi", JOptionPane.YES_NO_OPTION);
        
        if (confirm != JOptionPane.YES_OPTION) return;
        
        currentTransaction.setUserId(currentUser.getId());
        currentTransaction.setPaymentMethod((String) cmbPayment.getSelectedItem());
        
        if (transactionDAO.save(currentTransaction)) {
            JOptionPane.showMessageDialog(this, "Transaksi berhasil! No: " + 
                currentTransaction.getTransactionNumber());
            printReceipt();
            clearCart();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan transaksi!");
        }
    }
    
    private void printReceipt() {
        StringBuilder sb = new StringBuilder();
        sb.append("======== TOKO MAJU JAYA ========\n");
        sb.append("No: ").append(currentTransaction.getTransactionNumber()).append("\n");
        sb.append("Kasir: ").append(currentUser.getFullName()).append("\n");
        sb.append("--------------------------------\n");
        
        for (TransactionDetail d : cartItems) {
            sb.append(String.format("%-15s %2dx %10s\n",
                d.getProductName().substring(0, Math.min(15, d.getProductName().length())),
                d.getQuantity(),
                CurrencyUtils.formatRupiah(d.getSubtotal())));
        }
        
        sb.append("--------------------------------\n");
        sb.append(String.format("TOTAL: %20s\n", 
            CurrencyUtils.formatRupiah(currentTransaction.getGrandTotal())));
        sb.append(String.format("BAYAR: %20s\n", 
            CurrencyUtils.formatRupiah(currentTransaction.getAmountPaid())));
        sb.append(String.format("KEMBALI: %18s\n", 
            CurrencyUtils.formatRupiah(currentTransaction.getChangeAmount())));
        sb.append("======== TERIMA KASIH ==========\n");
        
        JTextArea ta = new JTextArea(sb.toString());
        ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(ta), "Struk", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void clearCart() {
        cartItems.clear();
        currentTransaction = new Transaction();
        refreshTable();
        txtBarcode.setText("");
        txtDiscount.setText("");
        txtAmountPaid.setText("");
        lblSubtotal.setText("Rp 0");
        lblTax.setText("Rp 0");
        lblGrandTotal.setText("Rp 0");
        lblChange.setText("Rp 0");
        txtBarcode.requestFocus();
    }
}