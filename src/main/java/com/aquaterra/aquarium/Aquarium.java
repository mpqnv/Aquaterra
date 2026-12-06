package com.aquaterra.aquarium;

import com.aquaterra.equipment.EquipmentTypes;
import com.aquaterra.fish.Fish;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Holds the fish and installed equipment for one aquarium.
 *
 * Fish membership is reflected in each fish's inAquarium flag.
 * Equipment is tracked by type, with at most one installed item per slot.
 */
public class Aquarium {
    private final int capacity;
    private final List<Fish> fish = new ArrayList<>();
    private final List<EquipmentTypes> equipmentList = new ArrayList<>();

    public Aquarium() {
        capacity = 6;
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

    public void addEquipment(EquipmentTypes newEquipment) {
        equipmentList.removeIf(e -> e.getSlot() == newEquipment.getSlot());
        equipmentList.add(newEquipment);
    }

    public boolean checkForEquipment(EquipmentTypes equipment) {
        for (EquipmentTypes installed : equipmentList) {
            if (installed.getSlot() == equipment.getSlot()
                    && installed.getTier() >= equipment.getTier()) {
                return true;
            }
        }
        return false;
    }
}