package com.supermarket.service;

import com.supermarket.model.Perishable;
import com.supermarket.model.NonPerishable;
import com.supermarket.model.Product;
import com.supermarket.util.FileHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Manages all products in the inventory.
 * Loads from inventory.txt on startup and saves back after every change.
 *
 * inventory.txt format:
 *   P001,Bread,2.50,50,PERISHABLE
 *   P004,Sugar,5.00,100,NON_PERISHABLE
 */
public class InventoryService {

    private String inventoryFile;

    // COLLECTIONS: All products are kept in this list while the app runs
    private List<Product> products;

    public InventoryService(String inventoryFile) {
        this.inventoryFile = inventoryFile;
        this.products = new ArrayList<>();
        loadFromFile();
    }

    // ---- FILE HANDLING: Load products from file into the list ----
    private void loadFromFile() {
        List<String> lines = FileHandler.readLines(inventoryFile);
        products.clear();

        for (String line : lines) {
            String[] parts = line.split(",");
            if (parts.length == 5) {
                String id       = parts[0].trim();
                String name     = parts[1].trim();
                double price    = Double.parseDouble(parts[2].trim());
                int stock       = Integer.parseInt(parts[3].trim());
                String category = parts[4].trim();

                // POLYMORPHISM: We create either Perishable or NonPerishable
                // but store it as a Product reference
                if (category.equals("PERISHABLE")) {
                    products.add(new Perishable(id, name, price, stock));
                } else {
                    products.add(new NonPerishable(id, name, price, stock));
                }
            }
        }
    }

    // ---- FILE HANDLING: Save all products back to file ----
    public synchronized void saveToFile() {
        // LAMBDA: convert each product to its file string format
        List<String> lines = products.stream()
                .map(Product::toFileString)
                .collect(Collectors.toList());
        FileHandler.writeLines(inventoryFile, lines);
    }

    // Find a product by its ID. Returns null if not found.
    public Product findById(String id) {
        // LAMBDA + STREAMS: search through the list
        return products.stream()
                .filter(p -> p.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    // Search products by name (partial match, case-insensitive)
    public List<Product> searchByName(String name) {
        // LAMBDA + STREAMS: filter products whose name contains the search text
        return products.stream()
                .filter(p -> p.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    // Add a brand new product
    public void addProduct(Product product) {
        products.add(product);
        saveToFile();
    }

    // Update an existing product's details
    public void updateProduct(String id, String newName, double newPrice, int newStock) {
        Product product = findById(id);
        if (product != null) {
            product.setName(newName);
            product.setPrice(newPrice);
            product.setStock(newStock);
            saveToFile();
        }
    }

    // Delete a product by ID
    public void deleteProduct(String id) {
        products.removeIf(p -> p.getId().equalsIgnoreCase(id));
        saveToFile();
    }

    // Get products that have low stock (below the given threshold)
    public List<Product> getLowStockProducts(int threshold) {
        // LAMBDA: filter only products with stock below threshold
        return products.stream()
                .filter(p -> p.getStock() < threshold)
                .collect(Collectors.toList());
    }

    // Return all products
    public List<Product> getAllProducts() {
        return products;
    }

    // Generate the next product ID automatically e.g. P009
    public String generateNextId() {
        int maxId = products.stream()
                .mapToInt(p -> Integer.parseInt(p.getId().replace("P", "")))
                .max()
                .orElse(0);
        return String.format("P%03d", maxId + 1);
    }
}
