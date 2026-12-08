package com.aquaterra.model;

/** Defines equipment available in the game and the slots they occupy. */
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

    /** Identifies the aquarium equipment slot used for a type of equipment. */
    public enum Slot {
        FILTER, HEATER, AIRPUMP, AUTOFEEDER, LIGHT, CONDITIONER, THERMOMETER
    }

    public static final double COIN_MODIFIER_PER_TIER = 0.02;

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

    /** Fraction of a fish's coin value earned as a bonus; grows with tier (2% per tier). */
    public double getCoinModifier() {
        return COIN_MODIFIER_PER_TIER * tier;
    }

    /**
     * Returns the next equipment tier for this item's slot, if one exists.
     *
     * @return next tier, or null if no higher tier is defined
     */
    public EquipmentTypes getNextTier() {
        return find(slot, tier + 1);
    }

    /**
     * Finds an equipment type matching a slot and tier.
     *
     * @param slot equipment slot
     * @param tier equipment tier
     * @return matching type, or null if none exists
     */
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