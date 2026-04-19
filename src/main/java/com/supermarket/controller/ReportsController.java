package com.supermarket.controller;

import com.supermarket.model.Employee;
import com.supermarket.service.InventoryService;
import com.supermarket.service.POSService;
import com.supermarket.util.FileHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.util.List;

/**
 * Controls the Reports screen.
 * Shows all past transactions and any low stock alerts from the monitor thread.
 */
public class ReportsController {

    @FXML private ListView<String> transactionListView;
    @FXML private ListView<String> alertsListView;

    private Employee         employee;
    private InventoryService inventoryService;
    private POSService       posService;
    private String           transactionsFile;
    private String           alertsFile;

    // A label used for navigating back (grabbed from scene)
    private Label backLabel;

    public void initialize(Employee employee, InventoryService inventoryService,
                           POSService posService,
                           String transactionsFile, String alertsFile) {
        this.employee         = employee;
        this.inventoryService = inventoryService;
        this.posService       = posService;
        this.transactionsFile = transactionsFile;
        this.alertsFile       = alertsFile;

        loadReports();
    }

    private void loadReports() {
        // Load transactions from file
        transactionListView.getItems().clear();
        List<String> transactions = FileHandler.readLines(transactionsFile);

        if (transactions.isEmpty()) {
            transactionListView.getItems().add("No transactions recorded yet.");
        } else {
            // LAMBDA: add each transaction line to the list
            transactions.forEach(line -> transactionListView.getItems().add(formatTransaction(line)));
        }

        // Load alerts from file
        alertsListView.getItems().clear();
        List<String> alerts = FileHandler.readLines(alertsFile);

        if (alerts.isEmpty()) {
            alertsListView.getItems().add("No alerts yet. Stock levels are fine.");
        } else {
            alerts.forEach(alert -> alertsListView.getItems().add(alert));
        }
    }

    // Make the raw transaction line more readable for display
    // Format: TXN0001|2024-01-01 12:00:00|cashier|50.0|60.0|10.0
    private String formatTransaction(String line) {
        String[] parts = line.split("\\|");
        if (parts.length == 6) {
            return parts[0] + "  |  " + parts[1] + "  |  Cashier: " + parts[2]
                    + "  |  Total: MWK " + parts[3] + "  |  Change: MWK " + parts[5];
        }
        return line;
    }

    @FXML
    private void handleRefresh() {
        loadReports();
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/supermarket/views/dashboard.fxml"));
            Scene scene = new Scene(loader.load(), 900, 600);

            DashboardController controller = loader.getController();
            controller.initialize(employee, inventoryService, posService,
                    transactionsFile, alertsFile);

            Stage stage = (Stage) transactionListView.getScene().getWindow();
            stage.setTitle("Dashboard - " + employee.getUsername());
            stage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
