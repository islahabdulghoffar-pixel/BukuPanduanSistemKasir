package com.mycompany.pos.dao;

import com.mycompany.pos.database.DatabaseConnection;
import com.mycompany.pos.models.Transaction;
import com.mycompany.pos.models.TransactionDetail;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * DAO untuk transaksi penjualan
 * Mengimplementasikan transaction management untuk atomicity
 */
public class TransactionDAO {
    
    /**
     * Simpan transaksi baru dengan semua detail
     * Menggunakan database transaction (ACID)
     * @param transaction
     * @return 
     */
    public boolean save(Transaction transaction) {
    Connection conn = null;
    
    try {
        conn = DatabaseConnection.getConnection();
        conn.setAutoCommit(false);
        
        System.out.println("========================================");
        System.out.println("DEBUG SAVE TRANSACTION");
        System.out.println("User ID: " + transaction.getUserId());
        System.out.println("Subtotal: " + transaction.getSubtotal());
        System.out.println("Discount: " + transaction.getDiscountAmount());
        System.out.println("Tax: " + transaction.getTaxAmount());
        System.out.println("Grand Total: " + transaction.getGrandTotal());
        System.out.println("Payment Method: " + transaction.getPaymentMethod());
        System.out.println("Amount Paid: " + transaction.getAmountPaid());
        System.out.println("Change: " + transaction.getChangeAmount());
        System.out.println("Details count: " + transaction.getDetails().size());
        
        // 1. Generate nomor transaksi
        String transNumber = generateTransactionNumber(conn);
        transaction.setTransactionNumber(transNumber);
        System.out.println("Transaction Number: " + transNumber);
        
        // 2. Insert header
        String sqlHeader = "INSERT INTO transactions (transaction_number, user_id, subtotal, " +
                          "discount_amount, tax_amount, tax_percentage, grand_total, " +
                          "payment_method, amount_paid, change_amount) " +
                          "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        PreparedStatement stmtHeader = conn.prepareStatement(sqlHeader, 
                Statement.RETURN_GENERATED_KEYS);
        
        stmtHeader.setString(1, transaction.getTransactionNumber());
        stmtHeader.setInt(2, transaction.getUserId());
        stmtHeader.setBigDecimal(3, transaction.getSubtotal());
        stmtHeader.setBigDecimal(4, transaction.getDiscountAmount());
        stmtHeader.setBigDecimal(5, transaction.getTaxAmount());
        stmtHeader.setBigDecimal(6, transaction.getTaxPercentage());
        stmtHeader.setBigDecimal(7, transaction.getGrandTotal());
        stmtHeader.setString(8, transaction.getPaymentMethod());
        stmtHeader.setBigDecimal(9, transaction.getAmountPaid());
        stmtHeader.setBigDecimal(10, transaction.getChangeAmount());
        
        int affectedRows = stmtHeader.executeUpdate();
        System.out.println("Header inserted: " + affectedRows + " rows");
        
        if (affectedRows == 0) {
            System.out.println("ERROR: Header insert failed");
            conn.rollback();
            return false;
        }
        
        // 3. Get generated ID
        ResultSet generatedKeys = stmtHeader.getGeneratedKeys();
        if (!generatedKeys.next()) {
            System.out.println("ERROR: No generated key");
            conn.rollback();
            return false;
        }
        int transactionId = generatedKeys.getInt(1);
        transaction.setId(transactionId);
        System.out.println("Transaction ID: " + transactionId);
        
        // 4. Insert details dan update stok
        String sqlDetail = "INSERT INTO transaction_details (transaction_id, product_id, " +
                          "quantity, unit_price, subtotal) VALUES (?, ?, ?, ?, ?)";
        
        PreparedStatement stmtDetail = conn.prepareStatement(sqlDetail);
        ProductDAO productDAO = new ProductDAO();
        
        for (TransactionDetail detail : transaction.getDetails()) {
            System.out.println("Processing detail: " + detail.getProductName() + 
                             " Qty: " + detail.getQuantity());
            
            // Insert detail
            stmtDetail.setInt(1, transactionId);
            stmtDetail.setInt(2, detail.getProductId());
            stmtDetail.setInt(3, detail.getQuantity());
            stmtDetail.setBigDecimal(4, detail.getUnitPrice());
            stmtDetail.setBigDecimal(5, detail.getSubtotal());
            stmtDetail.addBatch();
            
            // Update stok
            boolean stockUpdated = productDAO.updateStock(
                detail.getProductId(), 
                -detail.getQuantity()
            );
            System.out.println("Stock updated: " + stockUpdated);
            
            if (!stockUpdated) {
                System.out.println("ERROR: Failed to update stock for " + detail.getProductName());
                conn.rollback();
                return false;
            }
        }
        
        stmtDetail.executeBatch();
        System.out.println("Details inserted successfully");
        
        // 5. Commit
        conn.commit();
        System.out.println("Transaction committed successfully");
        System.out.println("========================================");
        return true;
        
    } catch (SQLException e) {
        System.err.println("SQL ERROR: " + e.getMessage());
        if (conn != null) {
            try {
                conn.rollback();
                System.out.println("Rolled back due to error");
            } catch (SQLException ex) {
            }
        }
        return false;
    } catch (Exception e) {
        System.err.println("ERROR: " + e.getMessage());
        return false;
    } finally {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
            }
        }
    }
}
    
    /**
     * Generate nomor transaksi: TRX-YYYYMMDD-XXXX
     */
    private String generateTransactionNumber(Connection conn) throws SQLException {
        String datePrefix = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String prefix = "TRX-" + datePrefix + "-";
        
        String sql = "SELECT COUNT(*) as count FROM transactions " +
                     "WHERE DATE(transaction_date) = CURDATE()";
        
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            int count = 0;
            if (rs.next()) {
                count = rs.getInt("count");
            }
            
            return prefix + String.format("%04d", count + 1);
        }
    }
    
    /**
     * Ambil transaksi berdasarkan ID dengan detail
     * @param id
     * @return 
     */
    public Transaction getById(int id) {
        String sql = "SELECT t.*, u.full_name as cashier_name " +
                     "FROM transactions t " +
                     "JOIN users u ON t.user_id = u.id " +
                     "WHERE t.id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Transaction trans = mapResultSetToTransaction(rs);
                trans.setDetails(getTransactionDetails(id));
                return trans;
            }
        } catch (SQLException e) {
        }
        return null;
    }
    
    private List<TransactionDetail> getTransactionDetails(int transactionId) throws SQLException {
        List<TransactionDetail> details = new ArrayList<>();
        String sql = "SELECT td.*, p.name as product_name, p.barcode " +
                     "FROM transaction_details td " +
                     "JOIN products p ON td.product_id = p.id " +
                     "WHERE td.transaction_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, transactionId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                TransactionDetail detail = new TransactionDetail();
                detail.setId(rs.getInt("id"));
                detail.setTransactionId(rs.getInt("transaction_id"));
                detail.setProductId(rs.getInt("product_id"));
                detail.setProductName(rs.getString("product_name"));
                detail.setBarcode(rs.getString("barcode"));
                detail.setQuantity(rs.getInt("quantity"));
                detail.setUnitPrice(rs.getBigDecimal("unit_price"));
                detail.setSubtotal(rs.getBigDecimal("subtotal"));
                details.add(detail);
            }
        }
        return details;
    }
    
    /**
     * Laporan transaksi harian
     * @param date
     * @return 
     */
    public List<Transaction> getDailyReport(Date date) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT t.*, u.full_name as cashier_name " +
                     "FROM transactions t " +
                     "JOIN users u ON t.user_id = u.id " +
                     "WHERE DATE(t.transaction_date) = ? " +
                     "ORDER BY t.transaction_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, new java.sql.Date(date.getTime()));
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
        } catch (SQLException e) {
        }
        return transactions;
    }
    
    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        Transaction t = new Transaction();
        t.setId(rs.getInt("id"));
        t.setTransactionNumber(rs.getString("transaction_number"));
        t.setUserId(rs.getInt("user_id"));
        t.setCashierName(rs.getString("cashier_name"));
        t.setTransactionDate(rs.getTimestamp("transaction_date"));
        t.setSubtotal(rs.getBigDecimal("subtotal"));
        t.setDiscountAmount(rs.getBigDecimal("discount_amount"));
        t.setTaxAmount(rs.getBigDecimal("tax_amount"));
        t.setTaxPercentage(rs.getBigDecimal("tax_percentage"));
        t.setGrandTotal(rs.getBigDecimal("grand_total"));
        t.setPaymentMethod(rs.getString("payment_method"));
        t.setAmountPaid(rs.getBigDecimal("amount_paid"));
        t.setChangeAmount(rs.getBigDecimal("change_amount"));
        return t;
    }
}