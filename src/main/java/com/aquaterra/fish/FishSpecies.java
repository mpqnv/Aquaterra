package com.aquaterra.fish;

import com.aquaterra.equipment.EquipmentTypes;
import java.util.Optional;

import static com.aquaterra.equipment.EquipmentTypes.*;

/** Defines fish species and their display, price, and optional equipment data. */
public enum FishSpecies {
    // CHANGED: every entry gets a 4th argument, the equipment the species needs
    GOLDFISH("Goldfish", 10.0, "goldfish.png", BASIC_FILTER),
    SEAHORSE("Sea Horse", 5.0, "seahorse.gif", AUTOFEEDER),
    YELLOWTANG("Yellow Tang", 3.0, "yellowtang.gif", LEDLIGHT),
    BETTA("Betta Fish", 7.0, "betta-fish.png", BASIC_HEATER),
    OCTOPUS("Octopus", 60.0, "octopus.png", THERMOMETER),
    SHARK("Shark", 100.0, "shark.gif", null),
    CLOWNFISH("Clownfish", 25.0, "clownfish.gif", WATERCONDITIONER);

    private final String speciesName;
    private final double price;
    private final String avatarPath;
    private final EquipmentTypes equipment;

    FishSpecies(String speciesName, double price, String avatarPath, EquipmentTypes equipment) {
        if (speciesName == null || speciesName.isBlank()) {
            throw new IllegalArgumentException("Species name cannot be blank");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        if (avatarPath == null || avatarPath.isBlank()) {
            throw new IllegalArgumentException("Avatar path cannot be blank");
        }
        this.speciesName = speciesName;
        this.price = price;
        this.avatarPath = avatarPath;
        this.equipment = equipment;
    }

    public String getSpeciesName() {
        return speciesName;
    }

    public double getPrice() {
        return price;
    }

    public String getAvatarPath() {
        return avatarPath;
    }

    public Optional<EquipmentTypes> getReqEquipment() {
        return Optional.ofNullable(equipment);
    }
}