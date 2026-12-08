package com.aquaterra.model;

/** Represents a piece of aquarium equipment owned or installed by the player. */
public class Equipment extends Product {
    private final EquipmentTypes equipmentType;

    /**
     * Creates equipment of the specified type.
     *
     * @param id unique product identifier
     * @param equipmentType equipment type
     * @throws IllegalArgumentException if the equipment type is null
     */
    public Equipment(String id, EquipmentTypes equipmentType) {
        super(id, requireEquipmentType(equipmentType).getPrice());
        this.equipmentType = equipmentType;
    }

    private static EquipmentTypes requireEquipmentType(EquipmentTypes equipmentType) {
        if (equipmentType == null) {
            throw new IllegalArgumentException("Equipment type cannot be null");
        }
        return equipmentType;
    }

    public EquipmentTypes getEquipmentType() {
        return equipmentType;
    }

    public String getName() {
        return equipmentType.getEquipmentName();
    }

    public EquipmentTypes.Slot getSlot() {
        return equipmentType.getSlot();
    }

    public int getTier() {
        return equipmentType.getTier();
    }
}