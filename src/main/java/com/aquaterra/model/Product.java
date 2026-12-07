package com.aquaterra.model;

public abstract class Product {
    private final String id;
    private final double price;

    public Product(String id, double price) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID cannot be blank");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        this.id = id;
        this.price = price;
    }

    public String getId() {
        return id;
    }

    public double getPrice() { return price; }
    public Class<? extends Product> getType() { return getClass(); }
}