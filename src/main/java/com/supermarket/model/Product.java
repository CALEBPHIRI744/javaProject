package com.supermarket.model;

/**
 * Abstract base class for all products in the supermarket.
 * ABSTRACTION: We define the common structure here but force
 * each subclass to implement getCategory() in their own way.
 * ENCAPSULATION: All fields are private, accessed via getters/setters.
 */
public abstract class Product {

    private String id;
    private String name;
    private double price;
    private int stock;

    // Constructor
    public Product(String id, String name, double price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    // ABSTRACTION: Every subclass MUST implement this method
    public abstract String getCategory();

    // --- Getters ---
    public String getId()    { return id; }
    public String getName()  { return name; }
    public double getPrice() { return price; }
    public int getStock()    { return stock; }

    // --- Setters ---
    public void setName(String name)   { this.name = name; }
    public void setPrice(double price) { this.price = price; }
    public void setStock(int stock)    { this.stock = stock; }

    // Reduce stock when a product is sold
    public void reduceStock(int quantity) {
        this.stock -= quantity;
    }

    // Used when saving product to file: "P001,Bread,2.50,50,PERISHABLE"
    public String toFileString() {
        return id + "," + name + "," + price + "," + stock + "," + getCategory();
    }

    // Used when displaying product in UI
    @Override
    public String toString() {
        return "[" + id + "] " + name + " - MWK " + price + " (Stock: " + stock + ")";
    }
}
