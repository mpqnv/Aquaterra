package com.aquaterra.model;

public abstract class Product {
    private final double price;

    public Product(String id, double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        this.price = price;
    }

    public double getPrice() {
        return this.price;
    }

    public Class <? extends Product> getType() {
        return this.getClass();
    }

}