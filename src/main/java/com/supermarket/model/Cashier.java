package com.supermarket.model;

/**
 * A Cashier is an employee who processes sales at the till.
 * INHERITANCE: Gets all Employee fields and methods.
 */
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
