package com.mycompany.pos.utils;

import com.mycompany.pos.models.Transaction;
import com.mycompany.pos.models.TransactionDetail;

import javax.print.*;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.Copies;
import javax.swing.*;
import java.awt.*;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Utility untuk mencetak struk thermal printer
 */
public class PrintUtils {
    
    /**
     * Mencetak struk ke printer thermal
     * @param transaction
     * @param details
     * @param storeName
     * @param storeAddress
     */
    public static void printReceipt(Transaction transaction, 
                                    List<TransactionDetail> details,
                                    String storeName,
                                    String storeAddress) {
        
        String receiptText = buildReceiptText(transaction, details, storeName, storeAddress);
        
        try {
            // Cari printer default
            PrintService printer = PrintServiceLookup.lookupDefaultPrintService();
            
            if (printer == null) {
                // Fallback: tampilkan di dialog jika printer tidak ada
                showInDialog(receiptText);
                return;
            }
            
            // Setup print job
            DocPrintJob job = printer.createPrintJob();
            Doc doc = new SimpleDoc(receiptText.getBytes("UTF-8"), 
                                   DocFlavor.BYTE_ARRAY.AUTOSENSE, 
                                   null);
            
            PrintRequestAttributeSet attrs = new HashPrintRequestAttributeSet();
            attrs.add(new Copies(1));
            
            // Kirim ke printer
            job.print(doc, attrs);
            
        } catch (UnsupportedEncodingException | PrintException e) {
            // Fallback ke dialog jika error
            showInDialog(receiptText);
        }
    }
    
    /**
     * Membangun teks struk
     */
    private static String buildReceiptText(Transaction transaction,
                                           List<TransactionDetail> details,
                                           String storeName,
                                           String storeAddress) {
        StringBuilder sb = new StringBuilder();
        String line = "--------------------------------\n";
        
        // Header toko
        sb.append("\n");
        sb.append(centerText(storeName.toUpperCase(), 32)).append("\n");
        if (storeAddress != null && !storeAddress.isEmpty()) {
            sb.append(centerText(storeAddress, 32)).append("\n");
        }
        sb.append(line);
        
        // Info transaksi
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        sb.append(String.format("No: %s\n", transaction.getTransactionNumber()));
        sb.append(String.format("Tgl: %s\n", sdf.format(transaction.getTransactionDate())));
        sb.append(String.format("Kasir: %s\n", transaction.getCashierName()));
        sb.append(line);
        
        // Daftar item
        for (TransactionDetail d : details) {
            String name = d.getProductName();
            // Potong nama jika terlalu panjang
            if (name.length() > 20) {
                name = name.substring(0, 17) + "...";
            }
            
            sb.append(String.format("%-20s\n", name));
            sb.append(String.format("%3d x %-10s %10s\n",
                d.getQuantity(),
                formatRibuan(d.getUnitPrice()),
                formatRibuan(d.getSubtotal())));
        }
        
        sb.append(line);
        
        // Rincian pembayaran
        sb.append(String.format("%-20s %10s\n", "Subtotal:", 
            formatRibuan(transaction.getSubtotal())));
        sb.append(String.format("%-20s %10s\n", "Diskon:", 
            formatRibuan(transaction.getDiscountAmount())));
        sb.append(String.format("%-20s %10s\n", "PPN (11%):", 
            formatRibuan(transaction.getTaxAmount())));
        sb.append("================================\n");
        sb.append(String.format("%-20s %10s\n", "TOTAL:", 
            formatRibuan(transaction.getGrandTotal())));
        sb.append(String.format("%-20s %10s\n", "Bayar:", 
            formatRibuan(transaction.getAmountPaid())));
        sb.append(String.format("%-20s %10s\n", "Kembali:", 
            formatRibuan(transaction.getChangeAmount())));
        sb.append(line);
        
        // Footer
        sb.append(centerText("Terima Kasih", 32)).append("\n");
        sb.append(centerText("Selamat Belanja Kembali", 32)).append("\n");
        sb.append("\n\n\n\n"); // Spasi untuk potong kertas
        
        return sb.toString();
    }
    
    /**
     * Menampilkan struk di dialog (fallback)
     */
    private static void showInDialog(String text) {
        JTextArea textArea = new JTextArea(text);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setEditable(false);
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 500));
        
        JOptionPane.showMessageDialog(null, scrollPane, 
            "Struk (Printer tidak tersedia)", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Memusatkan teks
     */
    private static String centerText(String text, int width) {
        if (text.length() >= width) {
            return text;
        }
        int padding = (width - text.length()) / 2;
        return " ".repeat(padding) + text;
    }
    
    /**
     * Format angka ribuan tanpa "Rp"
     */
    private static String formatRibuan(BigDecimal amount) {
        return CurrencyUtils.formatNumber(amount);
    }
}