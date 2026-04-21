package com.supermarket.threads;

import com.supermarket.model.Transaction;
import com.supermarket.util.FileHandler;

//Threading Writes the receipt to a file in the background.

public class ReceiptWriterThread implements Runnable {

    private String receiptsFile;
    private Transaction transaction;

    public ReceiptWriterThread(String receiptsFile, Transaction transaction) {
        this.receiptsFile = receiptsFile;
        this.transaction  = transaction;
    }

    //appending the full receipt text to the receipts file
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
