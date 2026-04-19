package com.supermarket.threads;

import com.supermarket.model.Product;
import com.supermarket.service.InventoryService;
import com.supermarket.util.FileHandler;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * THREADING: Runs in the background the whole time the app is open.
 * Every 30 seconds it checks if any product has low stock.
 * If it finds one, it writes a warning to alerts.txt.
 *
 * WHY A THREAD?
 * We do not want the cashier to have to manually check stock.
 * This thread does it automatically in the background without
 * interrupting the cashier who is busy serving customers.
 *
 * CONCURRENCY NOTE:
 * This thread reads stock levels at the same time the main thread
 * might be updating them after a sale. We use "synchronized" in
 * InventoryService.saveToFile() to prevent conflicts.
 */
public class StockMonitorThread implements Runnable {

    private InventoryService inventoryService;
    private String alertsFile;
    private int lowStockThreshold;

    // This flag controls whether the thread keeps running
    // Set it to false to stop the thread cleanly
    private boolean running;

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
                // THREADING: Sleep for 30 seconds before checking again
                // This lets other threads (like the main UI) run freely
                Thread.sleep(30000);
            } catch (InterruptedException e) {
                System.out.println("[StockMonitor] Thread interrupted. Stopping.");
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

            for (Product product : lowStockProducts) {
                String alert = "[" + timestamp + "] LOW STOCK WARNING: "
                        + product.getName() + " (ID: " + product.getId()
                        + ") only has " + product.getStock() + " units left!";

                System.out.println("[StockMonitor] " + alert);
                FileHandler.appendLine(alertsFile, alert);
            }
        } else {
            System.out.println("[StockMonitor] All stock levels are okay.");
        }
    }

    // Call this to stop the thread cleanly when app closes
    public void stop() {
        running = false;
    }
}
