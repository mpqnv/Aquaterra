package com.aquaterra.model;

public enum EquipmentTypes {
    FILTER("Filter", "Mechanical", 15.0, "filter.png"),
    HEATER("Water Heater", "Temperature", 20.0, "heater.png"),
    AIRPUMP("Air Pump", "Oxygen", 12.0, "airpump.png"),
    AUTOFEEDER("Auto Feeder", "Feeding", 30.0, "autofeeder.png"),
    LEDLIGHT("LED Light", "Lighting", 18.0, "ledlight.png"),
    WATERCONDITIONER("Water Conditioner", "Chemical", 8.0, "conditioner.png"),
    THERMOMETER("Thermometer", "Monitoring", 6.0, "thermometer.png");

    private final String equipmentName;
    private final String type;
    private final double price;
    private final String avatarPath;

    EquipmentTypes(String equipmentName, String type, double price, String avatarPath) {
        if (equipmentName == null || equipmentName.isBlank()) {
            throw new IllegalArgumentException("Equipment name cannot be blank");
        }
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Equipment type cannot be blank");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        if (avatarPath == null || avatarPath.isBlank()) {
            throw new IllegalArgumentException("Avatar path cannot be blank");
        }
        this.equipmentName = equipmentName;
        this.type = type;
        this.price = price;
        this.avatarPath = avatarPath;
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public String getType() {
        return type;
    }

    public double getPrice() {
        return price;
    }

    public String getAvatarPath() {
        return avatarPath;
    }
}