package com.supermarket.model;

//cashier implementation
public class Cashier extends Employee {

    public Cashier(String username, String password) {
        super(username, password, "CASHIER");
    }

    // POLYMORPHISM: Cashier's own version of getWelcomeMessage()
    @Override
    public String getWelcomeMessage() {
        return "Welcome, Cashier " + getUsername() + "! Ready to process sales.";
    }
}
