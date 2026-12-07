package com.aquaterra;

import com.aquaterra.model.EquipmentTypes;
import com.aquaterra.fish.FishSpecies;

import java.util.List;

/** Serializable snapshot of the player's game state. */
public record SaveData(
    double money,
    int fishFood,
    List<FishData> fish,
    List<EquipmentData> ownedEquipment,
    List<EquipmentTypes> installedEquipment
) {
    /** Serializable snapshot of a fish in the player's game. */
    public record FishData(
        String id,
        FishSpecies species,
        String name,
        double health,
        double hunger,
        boolean inAquarium
    ) {}

    /** Serializable snapshot of a piece of owned equipment. */
    public record EquipmentData(
        String id,
        EquipmentTypes equipmentType
    ) {}
}
