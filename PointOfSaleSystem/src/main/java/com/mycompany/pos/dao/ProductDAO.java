package com.mycompany.pos.dao;

import com.mycompany.pos.database.DatabaseConnection;
import com.mycompany.pos.models.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk manajemen produk
 * Termasuk pencarian barcode dan update stok
 */
public class ProductDAO {
    
    /**
     * Cari produk berdasarkan barcode (untuk scanner POS)
     * @param barcode
     * @return 
     */
    public Product getByBarcode(String barcode) {
        String sql = "SELECT p.*, c.name as category_name " +
                     "FROM products p " +
                     "LEFT JOIN categories c ON p.category_id = c.id " +
                     "WHERE p.barcode = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, barcode);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToProduct(rs);
            }
        } catch (SQLException e) {
        }
        return null;
    }
    
    public Product getById(int id) {
        String sql = "SELECT p.*, c.name as category_name " +
                     "FROM products p " +
                     "LEFT JOIN categories c ON p.category_id = c.id " +
                     "WHERE p.id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToProduct(rs);
            }
        } catch (SQLException e) {
        }
        return null;
    }
    
    public List<Product> getAll() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT p.*, c.name as category_name " +
                     "FROM products p " +
                     "LEFT JOIN categories c ON p.category_id = c.id " +
                     "ORDER BY p.name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        } catch (SQLException e) {
        }
        return products;
    }
    
    /**
     * Pencarian produk berdasarkan nama (LIKE)
     * @param keyword
     * @return 
     */
    public List<Product> searchByName(String keyword) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT p.*, c.name as category_name " +
                     "FROM products p " +
                     "LEFT JOIN categories c ON p.category_id = c.id " +
                     "WHERE p.name LIKE ? " +
                     "ORDER BY p.name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, "%" + keyword + "%");
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        } catch (SQLException e) {
        }
        return products;
    }
    
    /**
     * Update stok produk (untuk transaksi)
     * quantityChange bisa positif (tambah stok) atau negatif (kurangi stok)
     * @param productId
     * @param quantityChange
     * @return 
     */
    public boolean updateStock(int productId, int quantityChange) {
        String sql = "UPDATE products SET stock = stock + ? WHERE id = ? AND stock + ? >= 0";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, quantityChange);
            stmt.setInt(2, productId);
            stmt.setInt(3, quantityChange); // Validasi stok tidak negatif
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
        }
        return false;
    }
    
    public boolean insert(Product product) {
        String sql = "INSERT INTO products (barcode, name, category_id, purchase_price, " +
                     "selling_price, stock, unit, expiry_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, product.getBarcode());
            stmt.setString(2, product.getName());
            stmt.setInt(3, product.getCategoryId());
            stmt.setBigDecimal(4, product.getPurchasePrice());
            stmt.setBigDecimal(5, product.getSellingPrice());
            stmt.setInt(6, product.getStock());
            stmt.setString(7, product.getUnit());
            stmt.setDate(8, product.getExpiryDate() != null ? 
                            new java.sql.Date(product.getExpiryDate().getTime()) : null);
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    product.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
        }
        return false;
    }
    
    public boolean update(Product product) {
        String sql = "UPDATE products SET barcode = ?, name = ?, category_id = ?, " +
                     "purchase_price = ?, selling_price = ?, stock = ?, unit = ?, " +
                     "expiry_date = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, product.getBarcode());
            stmt.setString(2, product.getName());
            stmt.setInt(3, product.getCategoryId());
            stmt.setBigDecimal(4, product.getPurchasePrice());
            stmt.setBigDecimal(5, product.getSellingPrice());
            stmt.setInt(6, product.getStock());
            stmt.setString(7, product.getUnit());
            stmt.setDate(8, product.getExpiryDate() != null ? 
                            new java.sql.Date(product.getExpiryDate().getTime()) : null);
            stmt.setInt(9, product.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
        }
        return false;
    }
    
    public boolean delete(int id) {
        String sql = "DELETE FROM products WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
        }
        return false;
    }
    
    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getInt("id"));
        product.setBarcode(rs.getString("barcode"));
        product.setName(rs.getString("name"));
        product.setCategoryId(rs.getInt("category_id"));
        product.setCategoryName(rs.getString("category_name"));
        product.setPurchasePrice(rs.getBigDecimal("purchase_price"));
        product.setSellingPrice(rs.getBigDecimal("selling_price"));
        product.setStock(rs.getInt("stock"));
        product.setUnit(rs.getString("unit"));
        product.setExpiryDate(rs.getDate("expiry_date"));
        return product;
    }
}