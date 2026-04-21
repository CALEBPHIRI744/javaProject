package com.supermarket.service;

import com.supermarket.exception.InsufficientStockException;
import com.supermarket.exception.InvalidPaymentException;
import com.supermarket.exception.ProductNotFoundException;
import com.supermarket.model.Cart;
import com.supermarket.model.Coupon;
import com.supermarket.model.Product;
import com.supermarket.model.Transaction;
import com.supermarket.threads.ReceiptWriterThread;
import com.supermarket.util.FileHandler;

import java.util.List;

//Handles the full sale process which innclude applyin discount, payment, reduce stock, svae transaction record and receipt writing

public class POSService {

    private InventoryService inventoryService;
    private CouponService couponService;
    private Cart cart;
    private String transactionsFile;
    private String receiptsFile;
    private int transactionCounter;
    private Coupon appliedCoupon;

    public POSService(InventoryService inventoryService, CouponService couponService,
                      String transactionsFile, String receiptsFile) {
        this.inventoryService   = inventoryService;
        this.couponService      = couponService;
        this.transactionsFile   = transactionsFile;
        this.receiptsFile       = receiptsFile;
        this.cart               = new Cart();
        this.appliedCoupon      = null;
        this.transactionCounter = loadTransactionCount();
    }

    private int loadTransactionCount() {
        List<String> lines = FileHandler.readLines(transactionsFile);
        return lines.size();
    }

    //Adds a product to the cart.
    public void addToCart(String productId, int quantity)
            throws ProductNotFoundException, InsufficientStockException {

        Product product = inventoryService.findById(productId);
        if (product == null) {
            throw new ProductNotFoundException(
                    "Product ID '" + productId + "' was not found in inventory.");
        }
        if (product.getStock() < quantity) {
            throw new InsufficientStockException(
                    "Only " + product.getStock() + " units of '"
                    + product.getName() + "' are available.");
        }
        cart.addItem(product, quantity);
    }

    public Coupon applyCoupon(String code) {
        Coupon coupon = couponService.validateCoupon(code);
        if (coupon != null) {
            this.appliedCoupon = coupon;
        }
        return coupon;
    }

    // Remove the currently applied coupon
    public void removeCoupon() {
        this.appliedCoupon = null;
    }

    // Total AFTER discount (what the customer actually pays)
    public double getFinalTotal() {
        if (appliedCoupon != null) {
            return appliedCoupon.applyTo(cart.getTotal());
        }
        return cart.getTotal();
    }

    // Discount amount in MWK
    public double getDiscountAmount() {
        if (appliedCoupon != null) {
            return appliedCoupon.calculateDiscount(cart.getTotal());
        }
        return 0.0;
    }
    //EXCEPTION HANDLING throws if payment is too low and THREADING Launches ReceiptWriterThread in background.
    public Transaction checkout(double amountPaid, String cashierName)
            throws InvalidPaymentException {

        double finalTotal = getFinalTotal();

        if (amountPaid < finalTotal) {
            throw new InvalidPaymentException(
                    "Amount paid (MWK " + String.format("%.2f", amountPaid)
                    + ") is less than total (MWK " + String.format("%.2f", finalTotal) + ").");
        }

        transactionCounter++;
        String transactionId = String.format("TXN%04d", transactionCounter);

        // Build the transaction — use coupon constructor if coupon was applied
        Transaction transaction;
        if (appliedCoupon != null) {
            transaction = new Transaction(
                    transactionId, cart.getItems(),
                    cart.getTotal(), getDiscountAmount(), finalTotal,
                    amountPaid, cashierName, appliedCoupon.getCode()
            );
        } else {
            transaction = new Transaction(
                    transactionId, cart.getItems(),
                    cart.getTotal(), amountPaid, cashierName
            );
        }

        // Reduce stock for every sold item
        for (var item : cart.getItems()) {
            item.getProduct().reduceStock(item.getQuantity());
        }

        // Save updated stock to inventory file
        inventoryService.saveToFile();

        // Append summary line to transactions.txt
        FileHandler.appendLine(transactionsFile, transaction.toFileString());

        // THREADING: Write full receipt in background thread
        // so the POS screen stays responsive
        ReceiptWriterThread receiptWriter =
                new ReceiptWriterThread(receiptsFile, transaction);
        Thread thread = new Thread(receiptWriter);
        thread.setDaemon(true);
        thread.start();

        // Reset cart and coupon for next customer
        cart.clear();
        appliedCoupon = null;

        return transaction;
    }

    public Cart   getCart()           { return cart; }
    public double getTotal()          { return cart.getTotal(); }
    public Coupon getAppliedCoupon()  { return appliedCoupon; }
    public void   clearCart()         { cart.clear(); appliedCoupon = null; }
}
