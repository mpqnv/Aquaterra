package com.aquaterra.model;

/** Base type for products that have an identifier and a price. */
public abstract class Product {
    private final String id;
    private final double price;

    /**
     * Creates a product with an identifier and price.
     *
     * @param id non-blank product identifier
     * @param price non-negative product price
     * @throws IllegalArgumentException if the identifier is blank or price is negative
     */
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

    /**
     * Returns the runtime class of this product.
     *
     * @return product subtype
     */
    public Class<? extends Product> getType() { return getClass(); }
}