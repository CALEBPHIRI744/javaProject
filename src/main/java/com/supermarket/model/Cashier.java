package com.supermarket.model;

public class Cashier extends Employee {

    public Cashier(String username, String password) {
        super(username, password, "CASHIER");
    }

    //getWelcomeMessage() showing polymorphism since we are overiting the mehtod in the employee class
    @Override
    public String getWelcomeMessage() {
        return "Welcome, Cashier " + getUsername() + "! Ready to process sales.";
    }
}
