package com.supermarket.controller;

import com.supermarket.model.Cashier;
import com.supermarket.model.Employee;
import com.supermarket.service.AuthService;
import com.supermarket.service.CouponService;
import com.supermarket.service.InventoryService;
import com.supermarket.service.POSService;
import com.supermarket.threads.StockMonitorThread;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

//controlling login by validating the users woth what is available in the database
public class LoginController {

    @FXML private TextField     usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label         errorLabel;

    private static final String EMPLOYEES_FILE    = "data/employees.txt";
    private static final String INVENTORY_FILE    = "data/inventory.txt";
    private static final String TRANSACTIONS_FILE = "data/transactions.txt";
    private static final String RECEIPTS_FILE     = "data/receipts.txt";
    private static final String ALERTS_FILE       = "data/alerts.txt";
    private static final String COUPONS_FILE      = "data/coupons.txt";

    private AuthService authService = new AuthService(EMPLOYEES_FILE);

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter both username and password.");
            return;
        }

        Employee employee = authService.login(username, password);

        if (employee == null) {
            errorLabel.setText("Invalid username or password. Please try again.");
            return;
        }

        System.out.println(employee.getWelcomeMessage());

        // Create shared services passed to all controllers
        InventoryService inventoryService = new InventoryService(INVENTORY_FILE);
        CouponService    couponService    = new CouponService(COUPONS_FILE);
        POSService       posService       = new POSService(
                inventoryService, couponService, TRANSACTIONS_FILE, RECEIPTS_FILE);

        // Start background stock monitor thread
        StockMonitorThread monitor = new StockMonitorThread(
                inventoryService, ALERTS_FILE, 10);
        Thread monitorThread = new Thread(monitor);
        monitorThread.setDaemon(true);
        monitorThread.start();

        // Route to correct screen based on role
        if (employee instanceof Cashier) {
            openPOSScreen(employee, posService, inventoryService);
        } else {
            openDashboardScreen(employee, inventoryService, posService);
        }
    }

    private void openPOSScreen(Employee employee, POSService posService,
                                InventoryService inventoryService) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/supermarket/views/pos.fxml"));
            Scene scene = new Scene(loader.load(), 950, 650);

            POSController controller = loader.getController();
            controller.initialize(employee, posService, inventoryService);

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setTitle("POS - " + employee.getUsername());
            stage.setScene(scene);
        } catch (Exception e) {
            errorLabel.setText("Error loading POS screen: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void openDashboardScreen(Employee employee, InventoryService inventoryService,
                                      POSService posService) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/supermarket/views/dashboard.fxml"));
            Scene scene = new Scene(loader.load(), 900, 600);

            DashboardController controller = loader.getController();
            controller.initialize(employee, inventoryService, posService,
                    TRANSACTIONS_FILE, ALERTS_FILE);

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setTitle("Dashboard - " + employee.getUsername());
            stage.setScene(scene);
        } catch (Exception e) {
            errorLabel.setText("Error loading dashboard: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
