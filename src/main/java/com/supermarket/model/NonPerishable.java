package com.supermarket.model;
public class NonPerishable extends Product {

    public NonPerishable(String id, String name, double price, int stock) {
        super(id, name, price, stock);
    }

    @Override
    public String getCategory() {
        return "NON_PERISHABLE";
    }
}
