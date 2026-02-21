package com.mycompany.pos.models;

import java.math.BigDecimal;

/**
 * Model untuk item dalam transaksi (line item)
 * Merupakan weak entity dari Transaction
 */
public class TransactionDetail {
    private int id;
    private int transactionId;
    private int productId;
    private String productName;  // Denormalisasi untuk performa
    private String barcode;      // Denormalisasi untuk struk
    private int quantity;
    private BigDecimal unitPrice;   // Harga saat transaksi (historical)
    private BigDecimal subtotal;
    
    public TransactionDetail() {}
    
    /**
     * Kalkulasi subtotal otomatis
     * Dipanggil setelah set quantity atau unitPrice
     */
    public void calculateSubtotal() {
        if (unitPrice != null && quantity > 0) {
            this.subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        } else {
            this.subtotal = BigDecimal.ZERO;
        }
    }
    
    // Getters and Setters dengan auto-calculate
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getTransactionId() { return transactionId; }
    public void setTransactionId(int transactionId) { this.transactionId = transactionId; }
    
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    
    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }
    
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { 
        this.quantity = quantity;
        calculateSubtotal();
    }
    
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { 
        this.unitPrice = unitPrice;
        calculateSubtotal();
    }
    
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
}