package com.supermarket.service;

import com.supermarket.model.Cashier;
import com.supermarket.model.Employee;
import com.supermarket.model.Manager;
import com.supermarket.util.FileHandler;

import java.util.List;

/**
 * Handles login authentication.
 * Reads employees.txt and checks if the username and password match.
 *
 * employees.txt format:
 *   manager,manager123,MANAGER
 *   cashier,cashier123,CASHIER
 */
public class AuthService {

    private String employeesFile;

    public AuthService(String employeesFile) {
        this.employeesFile = employeesFile;
    }

    /**
     * Tries to log in with the given username and password.
     * Returns the Employee object (Cashier or Manager) if successful.
     * Returns null if login fails.
     *
     * POLYMORPHISM: The method returns an Employee reference
     * but the actual object is either a Cashier or Manager.
     */
    public Employee login(String username, String password) {
        List<String> lines = FileHandler.readLines(employeesFile);

        for (String line : lines) {
            // Each line: "username,password,ROLE"
            String[] parts = line.split(",");
            if (parts.length == 3) {
                String fileUsername = parts[0].trim();
                String filePassword = parts[1].trim();
                String fileRole     = parts[2].trim();

                // Check if username and password match
                if (fileUsername.equals(username) && filePassword.equals(password)) {
                    // Return the correct type based on role
                    if (fileRole.equals("MANAGER")) {
                        return new Manager(username, password);
                    } else if (fileRole.equals("CASHIER")) {
                        return new Cashier(username, password);
                    }
                }
            }
        }
        return null; // Login failed
    }
}
