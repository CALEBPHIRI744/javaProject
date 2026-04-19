package com.supermarket.model;

//staff members implementation
public abstract class Employee {

    private String username;
    private String password;
    private String role;

    public Employee(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role     = role;
    }

    // ABSTRACTION: Every subclass must define what they can do
    public abstract String getWelcomeMessage();

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole()     { return role; }
}
