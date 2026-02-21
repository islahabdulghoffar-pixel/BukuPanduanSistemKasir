package com.mycompany.pos.models;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Model untuk entitas Produk/Barang
 * Menggunakan BigDecimal untuk presisi moneter
 */
public class Product {
    private int id;
    private String barcode;
    private String name;
    private int categoryId;
    private String categoryName; // Untuk JOIN query
    private BigDecimal purchasePrice;  // Harga modal
    private BigDecimal sellingPrice;   // Harga jual
    private int stock;
    private String unit;
    private Date expiryDate;
    
    public Product() {}
    
    /**
     * Menghitung margin keuntungan absolut
     * @return 
     */
    public BigDecimal calculateMargin() {
        if (purchasePrice == null || sellingPrice == null) {
            return BigDecimal.ZERO;
        }
        return sellingPrice.subtract(purchasePrice);
    }
    
    /**
     * Menghitung persentase margin
     * @return 
     */
    public double getMarginPercentage() {
        if (purchasePrice == null || purchasePrice.compareTo(BigDecimal.ZERO) == 0) {
            return 0.0;
        }
        return calculateMargin()
                .divide(purchasePrice, 4, BigDecimal.ROUND_HALF_UP)
                .multiply(new BigDecimal(100))
                .doubleValue();
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    
    public BigDecimal getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(BigDecimal purchasePrice) { this.purchasePrice = purchasePrice; }
    
    public BigDecimal getSellingPrice() { return sellingPrice; }
    public void setSellingPrice(BigDecimal sellingPrice) { this.sellingPrice = sellingPrice; }
    
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    
    public Date getExpiryDate() { return expiryDate; }
    public void setExpiryDate(Date expiryDate) { this.expiryDate = expiryDate; }
}