package com.supermarket.controller;

import com.supermarket.model.Employee;
import com.supermarket.model.Product;
import com.supermarket.service.InventoryService;
import com.supermarket.service.POSService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

 // Controls the Inventory Management screen alowing the manager can add, edit, and delete products here.

public class InventoryController {

    @FXML private TableView<Product>           productTable;
    @FXML private TableColumn<Product, String> idColumn;
    @FXML private TableColumn<Product, String> nameColumn;
    @FXML private TableColumn<Product, String> priceColumn;
    @FXML private TableColumn<Product, String> stockColumn;
    @FXML private TableColumn<Product, String> categoryColumn;

    @FXML private TextField        idField;
    @FXML private TextField        nameField;
    @FXML private TextField        priceField;
    @FXML private TextField        stockField;
    @FXML private ComboBox<String> categoryCombo;
    @FXML private Label            formMessageLabel;
    @FXML private Label            statusLabel;

    private InventoryService inventoryService;
    private Employee         employee;
    private POSService       posService;
    private String           transactionsFile;
    private String           alertsFile;

    public void initialize(InventoryService inventoryService, Employee employee,
                           POSService posService,
                           String transactionsFile, String alertsFile) {
        this.inventoryService = inventoryService;
        this.employee         = employee;
        this.posService       = posService;
        this.transactionsFile = transactionsFile;
        this.alertsFile       = alertsFile;

        categoryCombo.getItems().addAll("PERISHABLE", "NON_PERISHABLE");
        categoryCombo.setValue("PERISHABLE");

        // LAMBDA: set up each table column to read the right product field
        idColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getId()));
        nameColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getName()));
        priceColumn.setCellValueFactory(data ->
                new SimpleStringProperty(String.format("MWK %.2f", data.getValue().getPrice())));
        stockColumn.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().getStock())));
        categoryColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getCategory()));

        // When manager clicks a row, fill the form with that product's data
        productTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, selectedProduct) -> {
                    if (selectedProduct != null) {
                        idField.setText(selectedProduct.getId());
                        nameField.setText(selectedProduct.getName());
                        priceField.setText(String.valueOf(selectedProduct.getPrice()));
                        stockField.setText(String.valueOf(selectedProduct.getStock()));
                        categoryCombo.setValue(selectedProduct.getCategory());
                    }
                });

        loadTable();
    }

    private void loadTable() {
        productTable.setItems(
                FXCollections.observableArrayList(inventoryService.getAllProducts()));
        statusLabel.setText("Total products: " + inventoryService.getAllProducts().size());
    }

    //befoe adding check the product existence
    @FXML
    private void handleAdd() {
        if (!validateForm()) return;

        String name  = nameField.getText().trim();
        int    stock = Integer.parseInt(stockField.getText().trim());
        Product existing = inventoryService.findByName(name);

        if (existing != null) {
            // Product already exists — add stock instead of duplicating
            inventoryService.addStockToExisting(existing.getId(), stock);

            showMessage("'" + name + "' already exists. Added " + stock
                            + " units to existing stock. New stock: "
                            + inventoryService.findById(existing.getId()).getStock(),
                    true);
        } else {
            // Brand new product shoudl be  created
            String  newId    = inventoryService.generateNextId();
            double  price    = Double.parseDouble(priceField.getText().trim());
            String  category = categoryCombo.getValue();

            Product product;
            if (category.equals("PERISHABLE")) {
                product = new com.supermarket.model.Perishable(newId, name, price, stock);
            } else {
                product = new com.supermarket.model.NonPerishable(newId, name, price, stock);
            }

            inventoryService.addProduct(product);
            showMessage("New product added with ID: " + newId, true);
        }

        loadTable();
        handleClear();
    }

    //update product function to make the changes are saved to the file
    @FXML
    private void handleUpdate() {
        String id = idField.getText().trim();

        if (id.isEmpty()) {
            showMessage("Please click a product in the table first, then edit and update.", false);
            return;
        }
        if (!validateForm()) return;

        String name     = nameField.getText().trim();
        double price    = Double.parseDouble(priceField.getText().trim());
        int    stock    = Integer.parseInt(stockField.getText().trim());
        String category = categoryCombo.getValue(); // FIX: was missing before

        // Pass all 5 fields including category
        inventoryService.updateProduct(id, name, price, stock, category);

        showMessage("Product " + id + " updated successfully.", true);
        loadTable();
        handleClear();
    }

    @FXML
    private void handleDelete() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Please click a product in the table first, then click Delete.", false);
            return;
        }

        // Show confirmation before deleting
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete " + selected.getName() + "?");
        confirm.setContentText("This will permanently remove the product from inventory.");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                inventoryService.deleteProduct(selected.getId());
                showMessage("'" + selected.getName() + "' deleted successfully.", true);
                loadTable();
                handleClear();
            }
        });
    }

    @FXML
    private void handleClear() {
        idField.clear();
        nameField.clear();
        priceField.clear();
        stockField.clear();
        categoryCombo.setValue("PERISHABLE");
        formMessageLabel.setText("");
        productTable.getSelectionModel().clearSelection();
    }

    // Validate that all form fields have proper values
    private boolean validateForm() {
        try {
            if (nameField.getText().trim().isEmpty()) {
                showMessage("Product name cannot be empty.", false);
                return false;
            }
            if (priceField.getText().trim().isEmpty()) {
                showMessage("Price cannot be empty.", false);
                return false;
            }
            if (stockField.getText().trim().isEmpty()) {
                showMessage("Stock cannot be empty.", false);
                return false;
            }
            double price = Double.parseDouble(priceField.getText().trim());
            int stock    = Integer.parseInt(stockField.getText().trim());

            if (price <= 0) {
                showMessage("Price must be greater than 0.", false);
                return false;
            }
            if (stock < 0) {
                showMessage("Stock cannot be negative.", false);
                return false;
            }
            return true;

        } catch (NumberFormatException e) {
            showMessage("Price must be a decimal number and Stock must be a whole number.", false);
            return false;
        }
    }

    // Helper to set message label with green (success) or red (error) colour
    private void showMessage(String text, boolean success) {
        formMessageLabel.setText(text);
        formMessageLabel.setStyle(success
                ? "-fx-text-fill: #4ecca3; -fx-font-size: 12px;"
                : "-fx-text-fill: #ff6b6b; -fx-font-size: 12px;");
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

            Stage stage = (Stage) nameField.getScene().getWindow();
            stage.setTitle("Dashboard - " + employee.getUsername());
            stage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}