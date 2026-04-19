package com.supermarket.controller;

import com.supermarket.exception.InsufficientStockException;
import com.supermarket.exception.InvalidPaymentException;
import com.supermarket.exception.ProductNotFoundException;
import com.supermarket.model.CartItem;
import com.supermarket.model.Employee;
import com.supermarket.model.Transaction;
import com.supermarket.service.InventoryService;
import com.supermarket.service.POSService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controls the POS (Point of Sale) screen.
 * The cashier uses this to add products to the cart and process payment.
 */
public class POSController {

    @FXML private Label    cashierLabel;
    @FXML private TextField productIdField;
    @FXML private TextField quantityField;
    @FXML private Label    messageLabel;
    @FXML private ListView<String> productListView;
    @FXML private ListView<String> cartListView;
    @FXML private Label    totalLabel;
    @FXML private TextField amountPaidField;
    @FXML private Label    checkoutMessageLabel;

    private Employee         employee;
    private POSService       posService;
    private InventoryService inventoryService;

    // Called by LoginController after the FXML loads
    public void initialize(Employee employee, POSService posService,
                           InventoryService inventoryService) {
        this.employee         = employee;
        this.posService       = posService;
        this.inventoryService = inventoryService;

        cashierLabel.setText("Cashier: " + employee.getUsername());
        loadProductList();
    }

    // Show all available products in the left list for the cashier to reference
    private void loadProductList() {
        productListView.getItems().clear();
        // LAMBDA: convert each product to string and add to list
        inventoryService.getAllProducts().forEach(p -> productListView.getItems().add(p.toString()));
    }

    @FXML
    private void handleAddToCart() {
        String productId = productIdField.getText().trim();
        String quantityText = quantityField.getText().trim();

        if (productId.isEmpty() || quantityText.isEmpty()) {
            messageLabel.setText("Please enter a Product ID and Quantity.");
            return;
        }

        // EXCEPTION HANDLING: Wrap in try-catch for our custom exceptions
        try {
            int quantity = Integer.parseInt(quantityText);
            if (quantity <= 0) {
                messageLabel.setText("Quantity must be greater than 0.");
                return;
            }

            posService.addToCart(productId, quantity);
            messageLabel.setStyle("-fx-text-fill: #4ecca3;");
            messageLabel.setText("Item added to cart.");

            // Clear input fields
            productIdField.clear();
            quantityField.clear();

            // Refresh the cart display
            refreshCart();

        } catch (NumberFormatException e) {
            messageLabel.setText("Quantity must be a whole number.");
        } catch (ProductNotFoundException e) {
            // Our custom exception: product ID does not exist
            messageLabel.setText(e.getMessage());
        } catch (InsufficientStockException e) {
            // Our custom exception: not enough stock
            messageLabel.setText(e.getMessage());
        }
    }

    // Update the cart list view and total label
    private void refreshCart() {
        cartListView.getItems().clear();
        for (CartItem item : posService.getCart().getItems()) {
            cartListView.getItems().add(item.toString());
        }
        totalLabel.setText(String.format("MWK %.2f", posService.getTotal()));
    }

    @FXML
    private void handleCheckout() {
        if (posService.getCart().isEmpty()) {
            checkoutMessageLabel.setStyle("-fx-text-fill: #ff6b6b;");
            checkoutMessageLabel.setText("Cart is empty. Add items before checkout.");
            return;
        }

        String amountText = amountPaidField.getText().trim();
        if (amountText.isEmpty()) {
            checkoutMessageLabel.setStyle("-fx-text-fill: #ff6b6b;");
            checkoutMessageLabel.setText("Please enter the amount paid by the customer.");
            return;
        }

        // EXCEPTION HANDLING
        try {
            double amountPaid = Double.parseDouble(amountText);

            // This may throw InvalidPaymentException
            Transaction transaction = posService.checkout(amountPaid, employee.getUsername());

            // Show change to cashier
            checkoutMessageLabel.setStyle("-fx-text-fill: #4ecca3;");
            checkoutMessageLabel.setText(
                    "Sale complete! Change: MWK " + String.format("%.2f", transaction.getChange())
                    + "  |  Receipt is being saved...");

            // Clear all fields for next customer
            amountPaidField.clear();
            refreshCart();
            loadProductList(); // refresh stock numbers

        } catch (NumberFormatException e) {
            checkoutMessageLabel.setStyle("-fx-text-fill: #ff6b6b;");
            checkoutMessageLabel.setText("Amount paid must be a number.");
        } catch (InvalidPaymentException e) {
            // Our custom exception: amount paid is less than total
            checkoutMessageLabel.setStyle("-fx-text-fill: #ff6b6b;");
            checkoutMessageLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void handleClearCart() {
        posService.clearCart();
        refreshCart();
        messageLabel.setText("");
        checkoutMessageLabel.setText("");
    }

    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/supermarket/views/login.fxml"));
            Scene scene = new Scene(loader.load(), 500, 450);
            Stage stage = (Stage) cashierLabel.getScene().getWindow();
            stage.setTitle("Supermarket POS - Login");
            stage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
