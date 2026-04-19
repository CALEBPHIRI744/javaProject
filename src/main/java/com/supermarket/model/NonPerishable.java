package com.supermarket.model;

//Represents products that do not expire e.g. Sugar, Salt, Soap.
 //inheritance
public class NonPerishable extends Product {

    public NonPerishable(String id, String name, double price, int stock) {
        super(id, name, price, stock);
    }

    // POLYMORPHISM: This is our version of getCategory()
    @Override
    public String getCategory() {
        return "NON_PERISHABLE";
    }
}
