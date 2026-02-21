package com.mycompany.pos.utils;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Utility untuk formatting mata uang Rupiah (IDR)
 */
public class CurrencyUtils {
    
    // Formatter untuk locale Indonesia
    private static final NumberFormat currencyFormat = 
        NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    
    /**
     * Format BigDecimal menjadi format Rupiah
     * Contoh: 15000.00 → "Rp 15.000"
     * @param amount
     * @return 
     */
    public static String formatRupiah(BigDecimal amount) {
        if (amount == null) {
            return "Rp 0";
        }
        // Format dan bersihkan spasi berlebih
        String formatted = currencyFormat.format(amount);
        return formatted.replace("Rp", "Rp ").trim();
    }
    
    /**
     * Format double menjadi Rupiah
     * @param amount
     * @return 
     */
    public static String formatRupiah(double amount) {
        return formatRupiah(BigDecimal.valueOf(amount));
    }
    
    /**
     * Parse string Rupiah kembali ke BigDecimal
     * Contoh: "Rp 15.000" → 15000
     * @param text
     * @return 
     */
    public static BigDecimal parseRupiah(String text) {
        if (text == null || text.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        try {
            // Hapus semua karakter non-digit kecuali koma dan titik
            String clean = text.replaceAll("[^0-9.,]", "").replace(".", "").replace(",", ".");
            if (clean.isEmpty()) {
                return BigDecimal.ZERO;
            }
            return new BigDecimal(clean);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }
    
    /**
     * Format angka tanpa simbol mata uang (untuk struk)
     * @param amount
     * @return 
     */
    public static String formatNumber(BigDecimal amount) {
        if (amount == null) {
            return "0";
        }
        return String.format("%,.0f", amount).replace(",", ".");
    }
}