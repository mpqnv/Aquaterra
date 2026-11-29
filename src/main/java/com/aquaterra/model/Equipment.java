package com.aquaterra.model;

public class Equipment extends Product {
    private final EquipmentTypes equipmentType;
    private final String type;
    private final String name;

    public Equipment(String id, EquipmentTypes equipmentType) {
        super(id, requireEquipmentType(equipmentType).getPrice());
        this.equipmentType = equipmentType;
        this.name = equipmentType.getEquipmentName();
        this.type = equipmentType.getType();
    }

    public Equipment(String id, String name, String type) {
        this(id, name, type, 0.0);
    }

    public Equipment(String id, String name, String type, double price) {
        super(id, price);
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Equipment name cannot be blank");
        }
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Equipment type cannot be blank");
        }
        this.equipmentType = null;
        this.name = name;
        this.type = type;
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
        return name;
    }

    public String getExactType() {
        return type;
    }
}