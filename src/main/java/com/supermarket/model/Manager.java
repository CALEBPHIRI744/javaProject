package com.supermarket.model;

//A Manager  managing inventory and views reports.

public class Manager extends Employee {

    public Manager(String username, String password) {
        super(username, password, "MANAGER");
    }

    // POLYMORPHISM: Manager's own version of getWelcomeMessage()
    @Override
    public String getWelcomeMessage() {
        return "Welcome, Manager " + getUsername() + "! You have full access.";
    }
}
