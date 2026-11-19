package com.aquaterra.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Aquarium extends Product {
    private final int capacity;
    private final List<Fish> fish = new ArrayList<>();

    public Aquarium(String id, int capacity) {
        super(id);

        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be positive");
        }

        this.capacity = capacity;
    }

    public int getCapacity() {
        return capacity;
    }

    public List<Fish> getFish() {
        return List.copyOf(fish);
    }

    public boolean isFull() {
        return fish.size() >= capacity;
    }

    public boolean addFish(Fish newFish) {
        Objects.requireNonNull(newFish, "Fish must not be null");

        if (isFull() || newFish.getInAquarium() || fish.contains(newFish)) {
            return false;
        }

        fish.add(newFish);
        newFish.setInAquarium(true);
        return true;
    }

    public boolean removeFish(Fish existingFish) {
        if (!fish.remove(existingFish)) {
            return false;
        }

        existingFish.setInAquarium(false);
        return true;
    }
}