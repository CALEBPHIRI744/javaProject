package com.supermarket.model;


 //Abstract base class for all products in the supermarket.

public abstract class Product {

    private String id;
    private String name;
    private double price;
    private int stock;

    public Product(String id, String name, double price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public abstract String getCategory();


    public String getId()    { return id; }
    public String getName()  { return name; }
    public double getPrice() { return price; }
    public int getStock()    { return stock; }


    public void setName(String name)   { this.name = name; }
    public void setPrice(double price) { this.price = price; }
    public void setStock(int stock)    { this.stock = stock; }

    // Reduce stock when a product is sold
    public void reduceStock(int quantity) {
        this.stock -= quantity;
    }

    public String toFileString() {
        return id + "," + name + "," + price + "," + stock + "," + getCategory();
    }

    @Override
    public String toString() {
        return "[" + id + "] " + name + " - MWK " + price + " (Stock: " + stock + ")";
    }
}
