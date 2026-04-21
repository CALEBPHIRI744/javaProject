package com.supermarket.service;

import com.supermarket.model.Perishable;
import com.supermarket.model.NonPerishable;
import com.supermarket.model.Product;
import com.supermarket.util.FileHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

//Manages all products in the inventory by loading froom inventory file which inventory.txt
public class InventoryService {

    private String inventoryFile;
    private List<Product> products;

    public InventoryService(String inventoryFile) {
        this.inventoryFile = inventoryFile;
        this.products      = new ArrayList<>();
        loadFromFile();
    }

    // Load products from file into the list on startup
    private void loadFromFile() {
        List<String> lines = FileHandler.readLines(inventoryFile);
        products.clear();

        for (String line : lines) {
            String[] parts = FileHandler.splitLine(line); // ARRAYS: splitLine returns a raw String[]
            if (parts.length == 5) {
                String id       = parts[0].trim();
                String name     = parts[1].trim();
                double price    = Double.parseDouble(parts[2].trim());
                int    stock    = Integer.parseInt(parts[3].trim());
                String category = parts[4].trim();

                // POLYMORPHISM: store as Product but create correct subtype
                if (category.equals("PERISHABLE")) {
                    products.add(new Perishable(id, name, price, stock));
                } else {
                    products.add(new NonPerishable(id, name, price, stock));
                }
            }
        }
    }

    // Save all products back to file
    public synchronized void saveToFile() {
        List<String> lines = products.stream()
                .map(Product::toFileString)
                .collect(Collectors.toList());
        FileHandler.writeLines(inventoryFile, lines);
    }

    // Find a product by ID - returns null if not found
    public Product findById(String id) {
        return products.stream()
                .filter(p -> p.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }
//searching for a product while ignoring case sensitivity
    public Product findByName(String name) {
        return products.stream()
                .filter(p -> p.getName().equalsIgnoreCase(name.trim()))
                .findFirst()
                .orElse(null);
    }

    // Search products by partial name match
    public List<Product> searchByName(String name) {
        return products.stream()
                .filter(p -> p.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    // Add a new product
    public void addProduct(Product product) {
        products.add(product);
        saveToFile();
    }


   //Add stock quantity to an existing product

    public void addStockToExisting(String id, int extraStock) {
        Product product = findById(id);
        if (product != null) {
            product.setStock(product.getStock() + extraStock);
            saveToFile();
        }
    }

    //updating a product
    public void updateProduct(String id, String newName, double newPrice,
                              int newStock, String newCategory) {
        // Find the index of the product in the list
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId().equalsIgnoreCase(id)) {
                Product updated;
                if (newCategory.equals("PERISHABLE")) {
                    updated = new Perishable(id, newName, newPrice, newStock);
                } else {
                    updated = new NonPerishable(id, newName, newPrice, newStock);
                }

                // Replace the old one at the same position
                products.set(i, updated);
                saveToFile();
                return;
            }
        }
    }

    // Deleting a product using an id
    public void deleteProduct(String id) {
        products.removeIf(p -> p.getId().equalsIgnoreCase(id));
        saveToFile();
    }

    // Get products with stock below the given threshold
    public List<Product> getLowStockProducts(int threshold) {
        return products.stream()
                .filter(p -> p.getStock() < threshold)
                .collect(Collectors.toList());
    }

    public List<Product> getAllProducts() { return products; }

    // Auto-generate next product ID e.g. P009
    public String generateNextId() {
        int maxId = products.stream()
                .mapToInt(p -> {
                    try {
                        return Integer.parseInt(p.getId().replace("P", ""));
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .max()
                .orElse(0);
        return String.format("P%03d", maxId + 1);
    }
}
