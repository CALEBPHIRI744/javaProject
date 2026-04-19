package com.supermarket.model;

/**
 * Represents one line in the cart.
 * e.g. "Bread x 3 = MWK 7.50"
 * It holds the product and how many the customer is buying.
 */
public class CartItem {

    private Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    // Total cost for this line: price x quantity
    public double getSubtotal() {
        return product.getPrice() * quantity;
    }

    public Product getProduct()  { return product; }
    public int getQuantity()     { return quantity; }

    @Override
    public String toString() {
        return product.getName() + " x" + quantity + " = MWK " + getSubtotal();
    }
}
