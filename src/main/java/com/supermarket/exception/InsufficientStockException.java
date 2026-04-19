package com.supermarket.exception;

//low or out of scope implementation
public class InsufficientStockException extends Exception {
    public InsufficientStockException(String message) {
        super(message);
    }
}
