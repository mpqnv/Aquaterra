package com.aquaterra.model;

public abstract class Product {

    private final String id;
    private final double price;

    public Product(String id, double price) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Invalid product ID");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }

        this.id = id;
        this.price = price;
    }

    public String getId() {
        return this.id;
    }

    public double getPrice() {
        return this.price;
    }

}