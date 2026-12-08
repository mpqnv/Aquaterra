package com.aquaterra.model;

import com.aquaterra.fish.Fish;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Tracks the fish and equipment installed in the aquarium. */
public class Aquarium {
    private final int capacity;
    private final List<Fish> fish = new ArrayList<>();
    private final List<EquipmentTypes> equipmentList = new ArrayList<>();

    /** Creates an empty aquarium with the game's default capacity. */
    public Aquarium() {
        capacity = 6;
    }

    /**
     * Returns the maximum number of fish the aquarium can hold.
     *
     * @return aquarium fish capacity
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Returns an immutable snapshot of the fish currently in the aquarium.
     *
     * @return current aquarium fish
     */
    public List<Fish> getFish() {
        return List.copyOf(fish);
    }

    /**
     * Reports whether the aquarium has reached its fish capacity.
     *
     * @return true if no additional fish can be added
     */
    public boolean isFull() {
        return fish.size() >= capacity;
    }

    /**
     * Adds a fish if the aquarium has room and the fish is not already present.
     *
     * @param newFish fish to add; must not be null
     * @return true if the fish was added
     * @throws NullPointerException if newFish is null
     */
    public boolean addFish(Fish newFish) {
        Objects.requireNonNull(newFish, "Fish must not be null");

        if (isFull() || newFish.getInAquarium() || fish.contains(newFish)) {
            return false;
        }
        fish.add(newFish);
        newFish.setInAquarium(true);
        return true;
    }

    /**
     * Removes a fish from the aquarium.
     *
     * @param existingFish fish to remove
     * @return true if the fish was present and removed
     */
    public boolean removeFish(Fish existingFish) {
        if (!fish.remove(existingFish)) {
            return false;
        }
        existingFish.setInAquarium(false);

        return true;
    }

    /**
     * Installs equipment, replacing any installed equipment in the same slot.
     *
     * @param newEquipment equipment type to install
     */
    public void addEquipment(EquipmentTypes newEquipment) {
        equipmentList.removeIf(e -> e.getSlot() == newEquipment.getSlot());
        equipmentList.add(newEquipment);
    }

    /**
     * Checks whether installed equipment meets or exceeds the requested tier.
     *
     * @param equipment equipment type and tier to check
     * @return true if an equal or higher tier is installed in its slot
     */
    public boolean checkForEquipment(EquipmentTypes equipment) {
        for (EquipmentTypes installed : equipmentList) {
            if (installed.getSlot() == equipment.getSlot()
                    && installed.getTier() >= equipment.getTier()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns an immutable snapshot of installed equipment.
     *
     * @return installed equipment types
     */
    public List<EquipmentTypes> getInstalledEquipment() {
        // returns an unmodifiable shallow copy of equipmentList
        return List.copyOf(equipmentList);
    }
}