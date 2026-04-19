package com.supermarket.service;

import com.supermarket.exception.InsufficientStockException;
import com.supermarket.exception.InvalidPaymentException;
import com.supermarket.exception.ProductNotFoundException;
import com.supermarket.model.Cart;
import com.supermarket.model.Product;
import com.supermarket.model.Transaction;
import com.supermarket.threads.ReceiptWriterThread;
import com.supermarket.util.FileHandler;

import java.util.List;

/**
 * Handles the full sale process:
 * 1. Add items to cart
 * 2. Checkout - validate payment
 * 3. Reduce stock
 * 4. Save transaction record
 * 5. Trigger receipt writing in background thread
 */
public class POSService {

    private InventoryService inventoryService;
    private Cart cart;
    private String transactionsFile;
    private String receiptsFile;
    private int transactionCounter;

    public POSService(InventoryService inventoryService,
                      String transactionsFile, String receiptsFile) {
        this.inventoryService    = inventoryService;
        this.transactionsFile    = transactionsFile;
        this.receiptsFile        = receiptsFile;
        this.cart                = new Cart();
        this.transactionCounter  = loadTransactionCount();
    }

    // Count existing transactions so we can number new ones correctly
    private int loadTransactionCount() {
        List<String> lines = FileHandler.readLines(transactionsFile);
        return lines.size();
    }

    /**
     * Cashier enters a product ID and quantity.
     * Product is added to the cart if it exists and has enough stock.
     * EXCEPTION HANDLING: Throws custom exceptions for bad inputs.
     */
    public void addToCart(String productId, int quantity)
            throws ProductNotFoundException, InsufficientStockException {

        // EXCEPTION: product not found
        Product product = inventoryService.findById(productId);
        if (product == null) {
            throw new ProductNotFoundException(
                    "Product ID '" + productId + "' was not found in inventory.");
        }

        // EXCEPTION: not enough stock
        if (product.getStock() < quantity) {
            throw new InsufficientStockException(
                    "Only " + product.getStock() + " units of '"
                    + product.getName() + "' are available.");
        }

        cart.addItem(product, quantity);
    }

    /**
     * Cashier completes the sale.
     * EXCEPTION HANDLING: Throws if amount paid is too little.
     * THREADING: Launches ReceiptWriterThread to save receipt in background.
     */
    public Transaction checkout(double amountPaid, String cashierName)
            throws InvalidPaymentException {

        // EXCEPTION: payment too low
        if (amountPaid < cart.getTotal()) {
            throw new InvalidPaymentException(
                    "Amount paid (MWK " + amountPaid
                    + ") is less than total (MWK " + cart.getTotal() + ").");
        }

        // Generate transaction ID
        transactionCounter++;
        String transactionId = String.format("TXN%04d", transactionCounter);

        // Create the transaction record
        Transaction transaction = new Transaction(
                transactionId,
                cart.getItems(),
                cart.getTotal(),
                amountPaid,
                cashierName
        );

        // Reduce stock for every item sold
        for (var item : cart.getItems()) {
            item.getProduct().reduceStock(item.getQuantity());
        }

        // Save updated stock to file
        inventoryService.saveToFile();

        // Save a summary line to transactions.txt
        FileHandler.appendLine(transactionsFile, transaction.toFileString());

        // THREADING: Write the full receipt in a background thread
        // so the POS screen does not freeze while writing the file
        ReceiptWriterThread receiptWriter =
                new ReceiptWriterThread(receiptsFile, transaction);
        Thread thread = new Thread(receiptWriter);
        thread.setDaemon(true); // stops automatically when app closes
        thread.start();

        // Clear the cart for the next customer
        cart.clear();

        return transaction;
    }

    public Cart getCart()        { return cart; }
    public double getTotal()     { return cart.getTotal(); }
    public void clearCart()      { cart.clear(); }
}
