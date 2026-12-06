package com.aquaterra;

import com.aquaterra.model.EquipmentTypes;
import com.aquaterra.model.FishSpecies;

import java.util.List;

public record SaveData(
    double money,
    int fishFood,
    List<FishData> fish,
    List<EquipmentData> ownedEquipment,
    List<EquipmentTypes> installedEquipment
) {
    public record FishData(
        String id,
        FishSpecies species,
        String name,
        double health,
        double hunger,
        boolean inAquarium
    ) {}

    public record EquipmentData(
        String id,
        EquipmentTypes equipmentType
    ) {}
}
