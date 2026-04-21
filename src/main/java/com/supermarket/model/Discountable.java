package com.supermarket.model;
public interface Discountable {

    double calculateDiscount(double total);
    double applyTo(double total);
    default String getDiscountDescription() {
        return "Discount applied";
    }
}
