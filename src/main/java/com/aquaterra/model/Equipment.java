package com.aquaterra.model;

public class Equipment extends Product {
    private final String type;
    private final String name;

    public Equipment(String id, String name, String type) {
        this(id, name, type, 0.0);
    }

    public Equipment(String id, String name, String type, double price) {
        super(id, price);
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Equipment name cannot be blank");
        }
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Equipment type cannot be blank");
        }
        this.name = name;
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }


}
