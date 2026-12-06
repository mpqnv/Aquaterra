package com.aquaterra.equipment;

import com.aquaterra.product.Product;

/** A purchasable product that represents one specific equipment type. */
public class Equipment extends Product {
    private final EquipmentTypes equipmentType;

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