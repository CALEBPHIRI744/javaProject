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

/**
 * Controls the Inventory Management screen.
 * The manager can add, edit, and delete products here.
 */
public class InventoryController {

    @FXML private TableView<Product>            productTable;
    @FXML private TableColumn<Product, String>  idColumn;
    @FXML private TableColumn<Product, String>  nameColumn;
    @FXML private TableColumn<Product, String>  priceColumn;
    @FXML private TableColumn<Product, String>  stockColumn;
    @FXML private TableColumn<Product, String>  categoryColumn;

    @FXML private TextField idField;
    @FXML private TextField nameField;
    @FXML private TextField priceField;
    @FXML private TextField stockField;
    @FXML private ComboBox<String> categoryCombo;
    @FXML private Label formMessageLabel;
    @FXML private Label statusLabel;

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

        // Populate category dropdown
        categoryCombo.getItems().addAll("PERISHABLE", "NON_PERISHABLE");
        categoryCombo.setValue("PERISHABLE");

        // Set up table columns using LAMBDA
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

        // When a row is clicked, fill the form with that product's data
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

    @FXML
    private void handleAdd() {
        if (!validateForm()) return;

        // Generate a new ID automatically
        String newId = inventoryService.generateNextId();
        String name  = nameField.getText().trim();
        double price = Double.parseDouble(priceField.getText().trim());
        int stock    = Integer.parseInt(stockField.getText().trim());
        String cat   = categoryCombo.getValue();

        // POLYMORPHISM: create the right product type
        Product product;
        if (cat.equals("PERISHABLE")) {
            product = new com.supermarket.model.Perishable(newId, name, price, stock);
        } else {
            product = new com.supermarket.model.NonPerishable(newId, name, price, stock);
        }

        inventoryService.addProduct(product);
        formMessageLabel.setStyle("-fx-text-fill: #4ecca3;");
        formMessageLabel.setText("Product added with ID: " + newId);
        loadTable();
        handleClear();
    }

    @FXML
    private void handleUpdate() {
        if (idField.getText().trim().isEmpty()) {
            formMessageLabel.setStyle("-fx-text-fill: #ff6b6b;");
            formMessageLabel.setText("Select a product from the table to update.");
            return;
        }
        if (!validateForm()) return;

        inventoryService.updateProduct(
                idField.getText().trim(),
                nameField.getText().trim(),
                Double.parseDouble(priceField.getText().trim()),
                Integer.parseInt(stockField.getText().trim())
        );

        formMessageLabel.setStyle("-fx-text-fill: #4ecca3;");
        formMessageLabel.setText("Product updated successfully.");
        loadTable();
    }

    @FXML
    private void handleDelete() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            formMessageLabel.setStyle("-fx-text-fill: #ff6b6b;");
            formMessageLabel.setText("Please select a product from the table to delete.");
            return;
        }
        inventoryService.deleteProduct(selected.getId());
        formMessageLabel.setStyle("-fx-text-fill: #4ecca3;");
        formMessageLabel.setText("Product '" + selected.getName() + "' deleted.");
        loadTable();
        handleClear();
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

    // Basic form validation
    private boolean validateForm() {
        try {
            if (nameField.getText().trim().isEmpty()) {
                formMessageLabel.setStyle("-fx-text-fill: #ff6b6b;");
                formMessageLabel.setText("Product name cannot be empty.");
                return false;
            }
            Double.parseDouble(priceField.getText().trim());
            Integer.parseInt(stockField.getText().trim());
            return true;
        } catch (NumberFormatException e) {
            formMessageLabel.setStyle("-fx-text-fill: #ff6b6b;");
            formMessageLabel.setText("Price and Stock must be valid numbers.");
            return false;
        }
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
