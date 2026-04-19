package com.supermarket.model;

/**
 * A Manager is an employee who manages inventory and views reports.
 * INHERITANCE: Gets all Employee fields and methods.
 */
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
