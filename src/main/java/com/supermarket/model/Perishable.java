package com.supermarket.model;
public class Perishable extends Product {

    public Perishable(String id, String name, double price, int stock) {
        super(id, name, price, stock);
    }


    @Override
    public String getCategory() {
        return "PERISHABLE";
    }
}
