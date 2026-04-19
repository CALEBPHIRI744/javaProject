package com.supermarket.exception;

/**
 * Thrown when the cashier tries to sell more of a product
 * than what is currently in stock.
 * e.g. Only 3 breads left but cashier enters quantity 5.
 */
public class InsufficientStockException extends Exception {
    public InsufficientStockException(String message) {
        super(message);
    }
}
