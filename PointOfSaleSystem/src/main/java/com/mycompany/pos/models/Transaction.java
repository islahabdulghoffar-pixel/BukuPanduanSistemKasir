package com.mycompany.pos.models;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Model untuk header transaksi penjualan
 * Mengenkapsulasi logika bisnis perhitungan total
 */
public class Transaction {
    private int id;
    private String transactionNumber;
    private int userId;
    private String cashierName;
    private Timestamp transactionDate;
    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private BigDecimal taxAmount;
    private BigDecimal taxPercentage;
    private BigDecimal grandTotal;
    private String paymentMethod;
    private BigDecimal amountPaid;
    private BigDecimal changeAmount;
    private List<TransactionDetail> details;
    
    public Transaction() {
        this.details = new ArrayList<>();
        this.subtotal = BigDecimal.ZERO;
        this.discountAmount = BigDecimal.ZERO;
        this.taxAmount = BigDecimal.ZERO;
        this.grandTotal = BigDecimal.ZERO;
        this.amountPaid = BigDecimal.ZERO;
        this.changeAmount = BigDecimal.ZERO;
        this.taxPercentage = new BigDecimal("11.00"); // Default PPN 11%
    }
    
    /**
     * Menghitung subtotal, pajak, dan grand total dari details
     */
    public void calculateTotals() {
        // Sum subtotal dari semua detail
        this.subtotal = details.stream()
                .map(TransactionDetail::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Hitung pajak dari amount setelah diskon
        BigDecimal taxableAmount = subtotal.subtract(discountAmount);
        this.taxAmount = taxableAmount
                .multiply(taxPercentage)
                .divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
        
        // Grand total
        this.grandTotal = taxableAmount.add(taxAmount);
    }
    
    /**
     * Menghitung kembalian
     */
    public void calculateChange() {
        if (amountPaid != null && grandTotal != null) {
            this.changeAmount = amountPaid.subtract(grandTotal);
        }
    }
    
    /**
     * Menambah item ke transaksi
     * @param detail
     */
    public void addDetail(TransactionDetail detail) {
        this.details.add(detail);
    }
    
    /**
     * Menghapus item dari transaksi
     * @param detail
     */
    public void removeDetail(TransactionDetail detail) {
        this.details.remove(detail);
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getTransactionNumber() { return transactionNumber; }
    public void setTransactionNumber(String transactionNumber) { this.transactionNumber = transactionNumber; }
    
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public String getCashierName() { return cashierName; }
    public void setCashierName(String cashierName) { this.cashierName = cashierName; }
    
    public Timestamp getTransactionDate() { return transactionDate; }
    public void setTransactionDate(Timestamp transactionDate) { this.transactionDate = transactionDate; }
    
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }
    
    public BigDecimal getTaxAmount() { return taxAmount; }
    public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }
    
    public BigDecimal getTaxPercentage() { return taxPercentage; }
    public void setTaxPercentage(BigDecimal taxPercentage) { this.taxPercentage = taxPercentage; }
    
    public BigDecimal getGrandTotal() { return grandTotal; }
    public void setGrandTotal(BigDecimal grandTotal) { this.grandTotal = grandTotal; }
    
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    
    public BigDecimal getAmountPaid() { return amountPaid; }
    public void setAmountPaid(BigDecimal amountPaid) { this.amountPaid = amountPaid; }
    
    public BigDecimal getChangeAmount() { return changeAmount; }
    public void setChangeAmount(BigDecimal changeAmount) { this.changeAmount = changeAmount; }
    
    public List<TransactionDetail> getDetails() { return details; }
    public void setDetails(List<TransactionDetail> details) { this.details = details; }
}