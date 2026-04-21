package com.supermarket.model;

//Coupon implements Discountable to provide a body for calculateDiscount()

public class Coupon implements Discountable {

    private String  code;
    private double  discountPercent;
    private boolean active;

    public Coupon(String code, double discountPercent, boolean active) {
        this.code            = code;
        this.discountPercent = discountPercent;
        this.active          = active;
    }

    // INTERFACE METHODS (required by Discountable)
    @Override
    public double calculateDiscount(double total) {
        return total * (discountPercent / 100.0);
    }

    @Override
    public double applyTo(double total) {
        return total - calculateDiscount(total);
    }
    @Override
    public String getDiscountDescription() {
        return code + " — " + discountPercent + "% off";
    }


    public String  getCode()            { return code; }
    public double  getDiscountPercent() { return discountPercent; }
    public boolean isActive()           { return active; }

    @Override
    public String toString() {
        return code + " - " + discountPercent + "% off"
                + (active ? "" : " (INACTIVE)");
    }
}
