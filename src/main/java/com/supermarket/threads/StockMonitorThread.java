package com.supermarket.threads;

import com.supermarket.model.Product;
import com.supermarket.service.InventoryService;
import com.supermarket.util.FileHandler;
import javafx.application.Platform;
import javafx.scene.control.Alert;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

// THREADING: Runs in the background the whole time the app is open and brings a pop message when stock is low
 // Every 30 seconds it checks if any product has low stock.

public class StockMonitorThread implements Runnable {

    private InventoryService inventoryService;
    private String           alertsFile;
    private int              lowStockThreshold;
    private boolean          running;

    public StockMonitorThread(InventoryService inventoryService,
                              String alertsFile, int lowStockThreshold) {
        this.inventoryService  = inventoryService;
        this.alertsFile        = alertsFile;
        this.lowStockThreshold = lowStockThreshold;
        this.running           = true;
    }

    @Override
    public void run() {
        System.out.println("[StockMonitor] Started. Checking every 30 seconds...");

        while (running) {
            checkLowStock();

            try {
                // THREADING: Sleep 30 seconds — lets other threads run freely
                Thread.sleep(30000);
            } catch (InterruptedException e) {
                System.out.println("[StockMonitor] Stopped.");
                running = false;
            }
        }
    }

    private void checkLowStock() {
        List<Product> lowStockProducts =
                inventoryService.getLowStockProducts(lowStockThreshold);

        if (!lowStockProducts.isEmpty()) {
            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            // Build the alert message listing all low stock products
            StringBuilder message = new StringBuilder(
                    "The following products are running low:\n\n");

            for (Product product : lowStockProducts) {
                String alertLine = "[" + timestamp + "] LOW STOCK: "
                        + product.getName() + " (ID: " + product.getId()
                        + ") — only " + product.getStock() + " left!";


                FileHandler.appendLine(alertsFile, alertLine);


                message.append("• ").append(product.getName())
                       .append(" [").append(product.getId()).append("]")
                       .append(" — ").append(product.getStock()).append(" units left\n");
            }
            final String popupMessage = message.toString();
            Platform.runLater(() -> showLowStockAlert(popupMessage));

        } else {
            System.out.println("[StockMonitor] All stock levels are okay.");
        }
    }


     // Shows a JavaFX warning popup on screen by running the main thead
    private void showLowStockAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("⚠ Low Stock Alert");
        alert.setHeaderText("Stock Monitor has detected low stock!");
        alert.setContentText(message);
        alert.show();
    }

    public void stop() {
        running = false;
    }
}
