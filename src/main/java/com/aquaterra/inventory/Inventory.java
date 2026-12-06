package com.aquaterra.inventory;

import com.aquaterra.equipment.Equipment;
import com.aquaterra.equipment.EquipmentTypes;
import com.aquaterra.fish.Fish;
import com.aquaterra.food.FishFood;
import com.aquaterra.product.Product;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Stores the player's money, food supply, owned fish, and owned equipment.
 *
 * Fish may remain owned while also being placed in an aquarium.
 * Installed equipment is removed from this inventory when the game service installs it.
 */
public class Inventory {
    private int fishFood;
    private final List<Fish> ownedFish;
    private final List<Equipment> ownedEquipment = new ArrayList<>();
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
        if (product instanceof Equipment equipment) {
            for (Equipment existing : ownedEquipment) {
                if (existing.getId().equals(equipment.getId())) {
                    return false;
                }
                // reject if you already own this tier or better in the same slot
                if (existing.getSlot() == equipment.getSlot()
                        && existing.getTier() >= equipment.getTier()) {
                    return false;
                }
            }
            ownedEquipment.removeIf(e -> e.getSlot() == equipment.getSlot());
            ownedEquipment.add(equipment);
            return true;
        }
        if (product instanceof FishFood food) {
            fishFood += food.getQuantity();
            return true;
        }
        return false;
    }

    public List<Equipment> getOwnedEquipment() {
        return Collections.unmodifiableList(ownedEquipment);
    }

    public EquipmentTypes getInstalled(EquipmentTypes.Slot slot) {
        for (Equipment e : ownedEquipment) {
            if (e.getSlot() == slot) {
                return e.getEquipmentType();
            }
        }
        return null;
    }

    public boolean removeEquipment(Equipment equipment) {
        return ownedEquipment.remove(equipment);
    }

    public boolean useFishFood() {
        if (fishFood <= 0) {
            return false;
        }
        fishFood--;
        return true;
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

    public void addMoney(double amount) {
        if (amount >= 0) {
            this.money += amount;
        }
    }

    public boolean removeFish(Fish fish) {
        return ownedFish.remove(fish);
    }
}
