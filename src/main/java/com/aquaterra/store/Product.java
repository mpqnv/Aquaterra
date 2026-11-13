package com.aquaterra.store;

public interface Product {

    public final String id;

    public Product(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Invalid product ID");
        }

        this.id = id;
    }

    public String getId() {
        return this.id;
    }
}
