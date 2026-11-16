package com.aquaterra.model;

public class Equipment extends Product {
    private final String type;
    private final String name;
    public Equipment(String id, String name, String type) {
        super(id);
        this.name = name;
        this.type = type;
    }
}
