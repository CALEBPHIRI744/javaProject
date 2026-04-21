package com.supermarket.service;

import com.supermarket.model.Cashier;
import com.supermarket.model.Employee;
import com.supermarket.model.Manager;
import com.supermarket.util.FileHandler;

import java.util.List;

//Handles login authentication.

public class AuthService {

    private String employeesFile;

    public AuthService(String employeesFile) {
        this.employeesFile = employeesFile;
    }


    public Employee login(String username, String password) {
        List<String> lines = FileHandler.readLines(employeesFile);

        for (String line : lines) {
            String[] parts = FileHandler.splitLine(line);
            if (parts.length == 3) {
                String fileUsername = parts[0].trim();
                String filePassword = parts[1].trim();
                String fileRole     = parts[2].trim();

                // Username and password authentication
                if (fileUsername.equals(username) && filePassword.equals(password)) {
                    if (fileRole.equals("MANAGER")) {
                        return new Manager(username, password);
                    } else if (fileRole.equals("CASHIER")) {
                        return new Cashier(username, password);
                    }
                }
            }
        }
        return null;
    }
}
