package com.supermarket.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Represents a completed sale.
 * Created after the cashier clicks "Checkout" and payment is confirmed.
 */
public class Transaction {

    private String transactionId;
    private List<CartItem> items;
    private double total;
    private double amountPaid;
    private double change;
    private String cashierName;
    private String dateTime;

    public Transaction(String transactionId, List<CartItem> items,
                       double total, double amountPaid, String cashierName) {
        this.transactionId = transactionId;
        this.items         = items;
        this.total         = total;
        this.amountPaid    = amountPaid;
        this.change        = amountPaid - total;
        this.cashierName   = cashierName;
        // Automatically record the time of the transaction
        this.dateTime = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    /**
     * Generates a readable receipt as a String.
     * This receipt text is what gets saved to the receipts file by ReceiptWriterThread.
     */
    public String generateReceiptText() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("         SUPERMARKET RECEIPT            \n");
        sb.append("========================================\n");
        sb.append("Transaction ID : ").append(transactionId).append("\n");
        sb.append("Date & Time    : ").append(dateTime).append("\n");
        sb.append("Cashier        : ").append(cashierName).append("\n");
        sb.append("----------------------------------------\n");

        // LAMBDA: using forEach with a lambda to print each item
        items.forEach(item -> sb.append(item.toString()).append("\n"));

        sb.append("----------------------------------------\n");
        sb.append(String.format("TOTAL          : MWK %.2f%n", total));
        sb.append(String.format("AMOUNT PAID    : MWK %.2f%n", amountPaid));
        sb.append(String.format("CHANGE         : MWK %.2f%n", change));
        sb.append("========================================\n");
        sb.append("       Thank you for shopping!          \n");
        sb.append("========================================\n");
        return sb.toString();
    }

    // For saving a summary line to transactions.txt
    public String toFileString() {
        return transactionId + "|" + dateTime + "|" + cashierName
                + "|" + total + "|" + amountPaid + "|" + change;
    }

    // --- Getters ---
    public String getTransactionId() { return transactionId; }
    public double getTotal()         { return total; }
    public double getChange()        { return change; }
    public String getDateTime()      { return dateTime; }
    public String getCashierName()   { return cashierName; }
}
