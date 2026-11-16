package com.aquaterra.model;

public class Aquarium extends Product{
    private final int capacity;

    public Aquarium(String id, int capacity) {
        super(id);
        this.capacity = capacity;
    }
}
