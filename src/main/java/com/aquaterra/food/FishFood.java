package com.aquaterra.food;

import com.aquaterra.product.Product;

/** A purchasable product that adds a fixed quantity of food to inventory. */
public class FishFood extends Product {
    private final int quantity;

    public FishFood(String id, double price, int quantity) {
        super(id, price);

        if (!(price >= 0 && price <= Double.MAX_VALUE)) {
            throw new IllegalArgumentException("Invalid price");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        this.quantity = quantity;
    }

    public int getQuantity() {
        return quantity;
    }
}