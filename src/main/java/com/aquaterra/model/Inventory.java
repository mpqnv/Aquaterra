package com.aquaterra.model;

import com.aquaterra.fish.Fish;
import com.aquaterra.fish.FishFood;

import java.util.EnumMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Stores the player's money, fish food, fish, and equipment. */
public class Inventory {
    private int fishFood;
    private final List<Fish> ownedFish;
    private final List<Equipment> ownedEquipment = new ArrayList<>();
    private final Map<EquipmentTypes.Slot, EquipmentTypes> bestOwned = new EnumMap<>(EquipmentTypes.Slot.class);
    private double money;

    /**
     * Creates an inventory with the specified starting balances.
     *
     * @param startingMoney initial coin balance
     * @param startingFishFood initial fish food quantity
     * @throws IllegalArgumentException if either starting value is negative
     */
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

    /**
     * Adds a supported product to the inventory.
     *
     * @param product product to add
     * @return true if the product was accepted
     */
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
            }
            EquipmentTypes best = bestOwned.get(equipment.getSlot());
            if (best != null && best.getTier() >= equipment.getTier()) {
                return false; // already bought this tier or better
            }
            bestOwned.put(equipment.getSlot(), equipment.getEquipmentType());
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

    /**
     * Returns the equipment currently owned.
     *
     * @return an unmodifiable list of owned equipment
     */
    public List<Equipment> getOwnedEquipment() {
        return Collections.unmodifiableList(ownedEquipment);
    }

    /**
     * Returns the best owned equipment type for a slot.
     *
     * @param slot equipment slot to look up
     * @return best owned type for the slot, or null if none is owned
     */
    public EquipmentTypes getInstalled(EquipmentTypes.Slot slot) {
        return bestOwned.get(slot);
    }

    /**
     * Removes the specified equipment from the owned equipment list.
     *
     * @param equipment equipment to remove
     * @return true if the equipment was present and removed
     */
    public boolean removeEquipment(Equipment equipment) {
        return ownedEquipment.remove(equipment);
    }

    /**
     * Consumes one unit of fish food when any remains.
     *
     * @return true if a unit was consumed
     */
    public boolean useFishFood() {
        if (fishFood <= 0) {
            return false;
        }
        fishFood--;
        return true;
    }

    /**
     * Adds fish food when the supplied amount is positive.
     *
     * @param amount amount of fish food to add
     */
    public void addFishFood(int amount) {
        if (amount > 0) {
            fishFood += amount;
        }
    }

    public int getFishFood() {
        return fishFood;
    }

    /**
     * Returns the fish currently owned.
     *
     * @return an unmodifiable list of owned fish
     */
    public List<Fish> getOwnedFish() {
        return Collections.unmodifiableList(ownedFish);
    }

    public double getMoney() {
        return money;
    }

    /**
     * Sets the coin balance when the supplied value is non-negative.
     *
     * @param money new balance
     */
    public void setMoney(double money) {
        if (money >= 0) {
            this.money = money;
        }
    }

    /**
     * Removes a fish from the owned fish list.
     *
     * @param fish fish to remove
     * @return true if the fish was present and removed
     */
    public boolean removeFish(Fish fish) {
        return ownedFish.remove(fish);
    }
}
