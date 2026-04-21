package com.supermarket.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Transaction {

    private String        transactionId;
    private List<CartItem> items;
    private double        originalTotal;
    private double        discountAmount;
    private double        finalTotal;
    private double        amountPaid;
    private double        change;
    private String        cashierName;
    private String        couponCode;
    private String        dateTime;

    // Constructor WITHOUT coupon
    public Transaction(String transactionId, List<CartItem> items,
                       double total, double amountPaid, String cashierName) {
        this(transactionId, items, total, 0.0, total, amountPaid, cashierName, "NONE");
    }

    // Constructor WITH coupon discount
    public Transaction(String transactionId, List<CartItem> items,
                       double originalTotal, double discountAmount, double finalTotal,
                       double amountPaid, String cashierName, String couponCode) {
        this.transactionId = transactionId;
        this.items = items;
        this.originalTotal = originalTotal;
        this.discountAmount = discountAmount;
        this.finalTotal = finalTotal;
        this.amountPaid = amountPaid;
        this.change = amountPaid - finalTotal;
        this.cashierName = cashierName;
        this.couponCode = couponCode;
        this.dateTime = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    //Receipt generation after a complete sae
    public String generateReceiptText() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("         SUPERMARKET RECEIPT            \n");
        sb.append("========================================\n");
        sb.append("Transaction ID : ").append(transactionId).append("\n");
        sb.append("Date & Time    : ").append(dateTime).append("\n");
        sb.append("Cashier        : ").append(cashierName).append("\n");
        sb.append("----------------------------------------\n");

        // LAMBDA: print each cart item
        items.forEach(item -> sb.append(item.toString()).append("\n"));

        sb.append("----------------------------------------\n");
        sb.append(String.format("SUBTOTAL       : MWK %.2f%n", originalTotal));

        if (!couponCode.equals("NONE")) {
            sb.append(String.format("COUPON         : %s%n", couponCode));
            sb.append(String.format("DISCOUNT       : - MWK %.2f%n", discountAmount));
        }

        sb.append(String.format("TOTAL          : MWK %.2f%n", finalTotal));
        sb.append(String.format("AMOUNT PAID    : MWK %.2f%n", amountPaid));
        sb.append(String.format("CHANGE         : MWK %.2f%n", change));
        sb.append("========================================\n");
        sb.append("       Thank you for shopping!          \n");
        sb.append("========================================\n");
        return sb.toString();
    }

    public String toFileString() {
        return transactionId + "|" + dateTime + "|" + cashierName
                + "|" + finalTotal + "|" + amountPaid + "|" + change
                + "|" + couponCode;
    }

    public String getTransactionId()  { return transactionId; }
    public double getOriginalTotal()  { return originalTotal; }
    public double getDiscountAmount() { return discountAmount; }
    public double getFinalTotal()     { return finalTotal; }
    public double getTotal()          { return finalTotal; }
    public double getChange()         { return change; }
    public String getDateTime()       { return dateTime; }
    public String getCashierName()    { return cashierName; }
    public String getCouponCode()     { return couponCode; }
}
