package com.supermarket.exception;

/**
 * Thrown when the cashier enters a product ID that does not exist.
 * e.g. Cashier types "P999" but that product is not in inventory.
 */
public class ProductNotFoundException extends Exception {
    public ProductNotFoundException(String message) {
        super(message);
    }
}
