package com.supermarket.controller;

import com.supermarket.exception.InsufficientStockException;
import com.supermarket.exception.InvalidPaymentException;
import com.supermarket.exception.ProductNotFoundException;
import com.supermarket.model.CartItem;
import com.supermarket.model.Coupon;
import com.supermarket.model.Employee;
import com.supermarket.model.Transaction;
import com.supermarket.service.InventoryService;
import com.supermarket.service.POSService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

 // Controls the POS screen by handling the adding items, applying coupons, checkout, and receipt preview
public class POSController {

    @FXML private Label    cashierLabel;
    @FXML private TextField productIdField;
    @FXML private TextField quantityField;
    @FXML private Label    messageLabel;
    @FXML private TextField couponField;
    @FXML private Label    couponMessageLabel;
    @FXML private ListView<String> productListView;
    @FXML private ListView<String> cartListView;
    @FXML private Label    subtotalLabel;
    @FXML private Label    discountLabel;
    @FXML private Label    totalLabel;
    @FXML private TextField amountPaidField;
    @FXML private Label    checkoutMessageLabel;

    private Employee         employee;
    private POSService       posService;
    private InventoryService inventoryService;

    public void initialize(Employee employee, POSService posService,
                           InventoryService inventoryService) {
        this.employee         = employee;
        this.posService       = posService;
        this.inventoryService = inventoryService;

        cashierLabel.setText("Cashier: " + employee.getUsername());
        loadProductList();
    }

    private void loadProductList() {
        productListView.getItems().clear();
        // LAMBDA: convert each product to its display string
        inventoryService.getAllProducts()
                .forEach(p -> productListView.getItems().add(p.toString()));
    }

    @FXML
    private void handleAddToCart() {
        String productId   = productIdField.getText().trim();
        String quantityText = quantityField.getText().trim();

        if (productId.isEmpty() || quantityText.isEmpty()) {
            setMessage(messageLabel, "Please enter a Product ID and Quantity.", false);
            return;
        }

        // EXCEPTION HANDLING
        try {
            int quantity = Integer.parseInt(quantityText);
            if (quantity <= 0) {
                setMessage(messageLabel, "Quantity must be greater than 0.", false);
                return;
            }

            posService.addToCart(productId, quantity);
            setMessage(messageLabel, "Item added successfully.", true);
            productIdField.clear();
            quantityField.clear();
            refreshCart();

        } catch (NumberFormatException e) {
            setMessage(messageLabel, "Quantity must be a whole number.", false);
        } catch (ProductNotFoundException e) {
            setMessage(messageLabel, e.getMessage(), false);
        } catch (InsufficientStockException e) {
            setMessage(messageLabel, e.getMessage(), false);
        }
    }

    // couon handling to allow a reated discount to te product to be apllied

    @FXML
    private void handleApplyCoupon() {
        String code = couponField.getText().trim();
        if (code.isEmpty()) {
            setMessage(couponMessageLabel, "Please enter a coupon code.", false);
            return;
        }

        Coupon coupon = posService.applyCoupon(code);
        if (coupon != null) {
            setMessage(couponMessageLabel,
                    "✓ Coupon applied! " + coupon.getDiscountPercent() + "% off.", true);
        } else {
            setMessage(couponMessageLabel,
                    "Invalid or expired coupon code.", false);
        }
        couponField.clear();
        refreshCart();
    }

    @FXML
    private void handleRemoveCoupon() {
        posService.removeCoupon();
        setMessage(couponMessageLabel, "Coupon removed.", false);
        refreshCart();
    }

    // cat refreshing

    private void refreshCart() {
        cartListView.getItems().clear();
        for (CartItem item : posService.getCart().getItems()) {
            cartListView.getItems().add(item.toString());
        }

        double subtotal  = posService.getTotal();
        double discount  = posService.getDiscountAmount();
        double finalTotal = posService.getFinalTotal();

        subtotalLabel.setText(String.format("MWK %.2f", subtotal));
        discountLabel.setText(String.format("- MWK %.2f", discount));
        totalLabel.setText(String.format("MWK %.2f", finalTotal));
    }

    // check out method

    @FXML
    private void handleCheckout() {
        if (posService.getCart().isEmpty()) {
            setMessage(checkoutMessageLabel,
                    "Cart is empty. Add items before checkout.", false);
            return;
        }
        String amountText = amountPaidField.getText().trim();
        if (amountText.isEmpty()) {
            setMessage(checkoutMessageLabel,
                    "Please enter the amount paid by the customer.", false);
            return;
        }

        // exception handling
        try {
            double amountPaid = Double.parseDouble(amountText);

            Transaction transaction =
                    posService.checkout(amountPaid, employee.getUsername());

            // Show receipt preview popup BEFORE clearing screen
            showReceiptPreview(transaction);

            setMessage(checkoutMessageLabel,
                    "✓ Sale complete! Change: MWK "
                    + String.format("%.2f", transaction.getChange())
                    + "  |  Receipt saved in background.", true);

            amountPaidField.clear();
            couponMessageLabel.setText("");
            refreshCart();
            loadProductList();

        } catch (NumberFormatException e) {
            setMessage(checkoutMessageLabel, "Amount paid must be a number.", false);
        } catch (InvalidPaymentException e) {
            setMessage(checkoutMessageLabel, e.getMessage(), false);
        }
    }

    //Shows a popup window with the full receipt text.

    private void showReceiptPreview(Transaction transaction) {
        Stage receiptStage = new Stage();
        receiptStage.setTitle("Receipt - " + transaction.getTransactionId());
        receiptStage.initModality(Modality.APPLICATION_MODAL);

        TextArea receiptArea = new TextArea(transaction.generateReceiptText());
        receiptArea.setEditable(false);
        receiptArea.setStyle(
                "-fx-font-family: 'Courier New'; -fx-font-size: 13px;"
                + "-fx-control-inner-background: #1a1a2e; -fx-text-fill: #e0e0e0;"
                + "-fx-background-color: #1a1a2e;");
        receiptArea.setPrefSize(420, 420);

        Label threadNote = new Label(
                "✓ Receipt is being saved to file by ReceiptWriterThread (background thread)");
        threadNote.setStyle("-fx-text-fill: #4ecca3; -fx-font-size: 11px;"
                + "-fx-padding: 6; -fx-wrap-text: true;");

        Button closeBtn = new Button("Close");
        closeBtn.setStyle("-fx-background-color: #e94560; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-padding: 8 30; -fx-cursor: hand;"
                + "-fx-background-radius: 5;");
        closeBtn.setOnAction(e -> receiptStage.close());

        VBox layout = new VBox(10, receiptArea, threadNote, closeBtn);
        layout.setStyle("-fx-background-color: #1a1a2e; -fx-padding: 15;"
                + "-fx-alignment: center;");

        receiptStage.setScene(new Scene(layout));
        receiptStage.show();
    }

    @FXML
    private void handleClearCart() {
        posService.clearCart();
        refreshCart();
        messageLabel.setText("");
        checkoutMessageLabel.setText("");
        couponMessageLabel.setText("");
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

    // Helper to set label text and colour (green = success, red = error)
    private void setMessage(Label label, String text, boolean success) {
        label.setText(text);
        label.setStyle(success
                ? "-fx-text-fill: #4ecca3; -fx-font-size: 12px;"
                : "-fx-text-fill: #ff6b6b; -fx-font-size: 12px;");
    }
}
