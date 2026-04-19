package com.supermarket.model;

/**
 * Represents products that can expire e.g. Bread, Milk, Meat.
 * INHERITANCE: Perishable gets all fields and methods from Product
 * and just adds its own category label.
 */
public class Perishable extends Product {

    // Constructor just passes everything up to Product
    public Perishable(String id, String name, double price, int stock) {
        super(id, name, price, stock);
    }

    // POLYMORPHISM: This is our version of getCategory()
    @Override
    public String getCategory() {
        return "PERISHABLE";
    }
}
