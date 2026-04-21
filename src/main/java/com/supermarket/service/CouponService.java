package com.supermarket.service;

import com.supermarket.model.Coupon;
import com.supermarket.util.FileHandler;

import java.util.ArrayList;
import java.util.List;

//Loads coupons from the file  and validates a coupon code to apply the discount.

public class CouponService {

    private String couponsFile;
    private List<Coupon> coupons;

    public CouponService(String couponsFile) {
        this.couponsFile = couponsFile;
        this.coupons     = new ArrayList<>();
        loadCoupons();
    }

    // Read all coupons from file into the list
    private void loadCoupons() {
        List<String> lines = FileHandler.readLines(couponsFile);
        coupons.clear();

        for (String line : lines) {
            String[] parts = FileHandler.splitLine(line); // ARRAYS: raw String[] from FileHandler
            if (parts.length == 3) {
                String  code            = parts[0].trim();
                double  discountPercent = Double.parseDouble(parts[1].trim());
                boolean active          = Boolean.parseBoolean(parts[2].trim());
                coupons.add(new Coupon(code, discountPercent, active));
            }
        }
    }

    //Validates a coupon code entered by the cashier.

    public Coupon validateCoupon(String code) {
        // LAMBDA + STREAMS: search for matching coupon
        return coupons.stream()
                .filter(c -> c.getCode().equalsIgnoreCase(code) && c.isActive())
                .findFirst()
                .orElse(null);
    }

    public List<Coupon> getAllCoupons() {
        return coupons;
    }
}
