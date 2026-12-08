package com.aquaterra.fish;

import com.aquaterra.model.EquipmentTypes;

import java.util.Optional;

import static com.aquaterra.model.EquipmentTypes.*;

/** Defines the available fish species and their store and habitat properties. */
public enum FishSpecies {
    // The 4th argument is the equipment the species needs to survive; having it
    // installed also earns a coin bonus (see GameState.getEquipmentBonus).
    GOLDFISH("Goldfish", 10.0, "goldfish.png", BASIC_FILTER),
    SEAHORSE("Sea Horse", 75.0, "seahorse.gif", AUTOFEEDER),
    YELLOWTANG("Yellow Tang", 30.0, "yellowtang.gif", LEDLIGHT),
    BETTA("Betta Fish", 5.0, "betta-fish.png", BASIC_HEATER),
    OCTOPUS("Octopus", 100.0, "octopus.png", THERMOMETER),
    SHARK("Shark", 1000.0, "shark.gif", ULTRA_FILTER),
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

    /**
     * Returns the equipment required by this species, if any.
     *
     * @return required equipment, or an empty optional if none is required
     */
    public Optional<EquipmentTypes> getReqEquipment() {
        return Optional.ofNullable(equipment);
    }
}