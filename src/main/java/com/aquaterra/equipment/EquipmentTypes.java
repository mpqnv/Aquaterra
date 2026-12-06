package com.aquaterra.equipment;

/**
 * Equipment definitions, including their aquarium slot, upgrade tier, price, and image resource.
 */
public enum EquipmentTypes {
    BASIC_FILTER("Basic Filter", Slot.FILTER, 1, 15.0, "filter1.png"),
    COOLER_FILTER("Cooler Filter", Slot.FILTER, 2, 40.0, "filter2.png"),
    ULTRA_FILTER("Ultra Filter", Slot.FILTER, 3, 100.0, "filter3.png"),
    BASIC_HEATER("Water Heater", Slot.HEATER, 1, 20.0, "heater1.png"),
    ADVANCED_HEATER("Advanced Heater", Slot.HEATER, 2, 55.0, "heater2.png"),
    AIRPUMP("Air Pump", Slot.AIRPUMP, 1, 12.0, "airpump.png"),
    AUTOFEEDER("Auto Feeder", Slot.AUTOFEEDER, 1, 30.0, "autofeeder.png"),
    LEDLIGHT("LED Light", Slot.LIGHT, 1, 18.0, "ledlight.png"),
    WATERCONDITIONER("Water Conditioner", Slot.CONDITIONER, 1, 8.0, "conditioner.png"),
    THERMOMETER("Thermometer", Slot.THERMOMETER, 1, 6.0, "thermometer.png");

    /** The aquarium position occupied by an equipment type. */
    public enum Slot {
        FILTER, HEATER, AIRPUMP, AUTOFEEDER, LIGHT, CONDITIONER, THERMOMETER
    }

    private final String equipmentName;
    private final Slot slot;
    private final int tier;
    private final double price;
    private final String avatarPath;

    EquipmentTypes(String equipmentName, Slot slot, int tier, double price, String avatarPath) {
        if (equipmentName == null || equipmentName.isBlank()) {
            throw new IllegalArgumentException("Equipment name cannot be blank");
        }
        if (slot == null) {
            throw new IllegalArgumentException("Slot cannot be null");
        }
        if (tier < 1) {
            throw new IllegalArgumentException("Tier must be at least 1");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        if (avatarPath == null || avatarPath.isBlank()) {
            throw new IllegalArgumentException("Avatar path cannot be blank");
        }
        this.equipmentName = equipmentName;
        this.slot = slot;
        this.tier = tier;
        this.price = price;
        this.avatarPath = avatarPath;
    }

    public EquipmentTypes getNextTier() {
        return find(slot, tier + 1);
    }

    public static EquipmentTypes find(Slot slot, int tier) {
        for (EquipmentTypes t : values()) {
            if (t.slot == slot && t.tier == tier) {
                return t;
            }
        }
        return null;
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public Slot getSlot() {
        return slot;
    }

    public int getTier() {
        return tier;
    }

    public double getPrice() {
        return price;
    }

    public String getAvatarPath() {
        return avatarPath;
    }
}