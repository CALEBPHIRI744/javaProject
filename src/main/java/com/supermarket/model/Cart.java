package com.supermarket.model;

import java.util.ArrayList;
import java.util.List;
//cashier adding items before checkout
public class Cart {

    private List<CartItem> items;

    public Cart() {
        this.items = new ArrayList<>();
    }

    public void addItem(Product product, int quantity) {
        items.add(new CartItem(product, quantity));
    }

    public double getTotal() {
        double total = 0;
        for (CartItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    // Remove all items (called after checkout is complete)
    public void clear() {
        items.clear();
    }

    public List<CartItem> getItems() { return items; }

    public boolean isEmpty() { return items.isEmpty(); }

   //perishable list of products
    public static class Perishable extends Product {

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

    /**
     * Represents products that do not expire e.g. Sugar, Salt, Soap.
     * INHERITANCE: NonPerishable gets all fields and methods from Product.
     */
    public static class NonPerishable extends Product {

        public NonPerishable(String id, String name, double price, int stock) {
            super(id, name, price, stock);
        }

        // POLYMORPHISM: This is our version of getCategory()
        @Override
        public String getCategory() {
            return "NON_PERISHABLE";
        }
    }
}
