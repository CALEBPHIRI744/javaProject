package com.supermarket.exception;

/**
 * Thrown when the amount the customer pays is less than the total bill.
 * e.g. Total is MWK 50 but cashier enters MWK 30 as amount paid.
 */
public class InvalidPaymentException extends Exception {
    public InvalidPaymentException(String message) {
        super(message);
    }
}
