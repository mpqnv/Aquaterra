package com.aquaterra.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Inventory {
    private int fishFood;
    private final List<Fish> ownedFish;
    private double money;


    public Inventory(int startingMoney, int startingFishFood) {
        if (startingMoney < 0) {
            throw new IllegalArgumentException("Money cannot be negative");
        }
        if (startingFishFood < 0) {
            throw new IllegalArgumentException("Fish food cannot be negative");
        }
        this.money = startingMoney;
        this.fishFood = startingFishFood;
        this.ownedFish = new ArrayList<>();
    }

    public boolean addProduct(Product product) {
        if (product == null) {
            return false;
        }
        if (product instanceof Fish fish) {
            for (Fish existing : ownedFish) {
                if (existing.getId().equals(fish.getId())) {
                    return false;
                }
            }
            ownedFish.add(fish);
            return true;
        }
        return false;
    }

    public void addFishFood(int amount) {
        if (amount > 0) {
            fishFood += amount;
        }
    }

    public int getFishFood() {
        return fishFood;
    }

    public List<Fish> getOwnedFish() {
        return Collections.unmodifiableList(ownedFish);
    }

    public double getMoney() {
        return money;
    }

    public void setMoney(double money) {
        if (money >= 0) {
            this.money = money;
        }
    }

    public boolean removeFish(Fish fish) {
        return ownedFish.remove(fish);
    }
}
