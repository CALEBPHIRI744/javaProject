package com.supermarket.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the customer's shopping cart for one sale session.
 * The cashier adds items here before checking out.
 */
public class Cart {

    // ARRAYS / COLLECTIONS: ArrayList to hold all cart items
    private List<CartItem> items;

    public Cart() {
        this.items = new ArrayList<>();
    }

    // Add a product with a given quantity to the cart
    public void addItem(Product product, int quantity) {
        items.add(new CartItem(product, quantity));
    }

    // Calculate the full total of everything in the cart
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

    /**
     * Represents products that can expire e.g. Bread, Milk, Meat.
     * INHERITANCE: Perishable gets all fields and methods from Product
     * and just adds its own category label.
     */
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
