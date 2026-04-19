package com.supermarket.threads;

import com.supermarket.model.Transaction;
import com.supermarket.util.FileHandler;

/**
 * THREADING: Writes the receipt to a file in the background.
 *
 * WHY A THREAD?
 * Writing to a file can take a moment. If we do it on the main thread,
 * the POS screen freezes and the cashier cannot do anything.
 * By running it in a separate thread, the screen stays responsive
 * while the file is being written behind the scenes.
 *
 * Implements Runnable - the standard Java way to define a thread task.
 */
public class ReceiptWriterThread implements Runnable {

    private String receiptsFile;
    private Transaction transaction;

    public ReceiptWriterThread(String receiptsFile, Transaction transaction) {
        this.receiptsFile = receiptsFile;
        this.transaction  = transaction;
    }

    /**
     * This method runs in the background thread.
     * It appends the full receipt text to the receipts file.
     */
    @Override
    public void run() {
        System.out.println("[ReceiptWriter] Writing receipt for "
                + transaction.getTransactionId() + "...");

        String receiptText = transaction.generateReceiptText();
        FileHandler.appendLine(receiptsFile, receiptText);
        FileHandler.appendLine(receiptsFile, "\n"); // blank line between receipts

        System.out.println("[ReceiptWriter] Receipt saved successfully.");
    }
}
