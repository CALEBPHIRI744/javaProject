package com.supermarket.controller;

import com.supermarket.model.Employee;
import com.supermarket.service.InventoryService;
import com.supermarket.service.POSService;
import com.supermarket.util.FileHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

/**
 * Controls the Manager Dashboard screen.
 * Shows a summary and gives the manager access to Inventory and Reports.
 */
public class DashboardController {

    @FXML private Label managerLabel;
    @FXML private Label totalProductsLabel;
    @FXML private Label lowStockLabel;
    @FXML private Label totalTransactionsLabel;

    private Employee         employee;
    private InventoryService inventoryService;
    private POSService       posService;
    private String           transactionsFile;
    private String           alertsFile;

    public void initialize(Employee employee, InventoryService inventoryService,
                           POSService posService,
                           String transactionsFile, String alertsFile) {
        this.employee         = employee;
        this.inventoryService = inventoryService;
        this.posService       = posService;
        this.transactionsFile = transactionsFile;
        this.alertsFile       = alertsFile;

        managerLabel.setText("Logged in as: " + employee.getUsername());
        loadSummary();
    }

    private void loadSummary() {
        int totalProducts    = inventoryService.getAllProducts().size();
        int lowStockCount    = inventoryService.getLowStockProducts(10).size();
        int totalTransactions = FileHandler.readLines(transactionsFile).size();

        totalProductsLabel.setText("Total Products: " + totalProducts);
        lowStockLabel.setText("Low Stock Items (below 10): " + lowStockCount);
        totalTransactionsLabel.setText("Total Transactions: " + totalTransactions);
    }

    @FXML
    private void handleOpenInventory() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/supermarket/views/inventory.fxml"));
            Scene scene = new Scene(loader.load(), 950, 600);

            InventoryController controller = loader.getController();
            controller.initialize(inventoryService, employee, posService,
                    transactionsFile, alertsFile);

            Stage stage = (Stage) managerLabel.getScene().getWindow();
            stage.setTitle("Inventory Management");
            stage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleOpenReports() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/supermarket/views/reports.fxml"));
            Scene scene = new Scene(loader.load(), 900, 600);

            ReportsController controller = loader.getController();
            controller.initialize(employee, inventoryService, posService,
                    transactionsFile, alertsFile);

            Stage stage = (Stage) managerLabel.getScene().getWindow();
            stage.setTitle("Reports");
            stage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/supermarket/views/login.fxml"));
            Scene scene = new Scene(loader.load(), 500, 450);
            Stage stage = (Stage) managerLabel.getScene().getWindow();
            stage.setTitle("Supermarket POS - Login");
            stage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
