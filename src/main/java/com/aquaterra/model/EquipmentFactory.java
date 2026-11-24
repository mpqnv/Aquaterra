package com.aquaterra.model;

import java.util.Random;
import java.util.UUID;

public class EquipmentFactory {

    private static final Random random = new Random();

    public static Equipment createEquipment(EquipmentTypes type) {
        if (type == null) {
            throw new IllegalArgumentException("Equipment type cannot be null");
        }
        String id = UUID.randomUUID().toString();
        return new Equipment(id, type);
    }

    public static Equipment createRandomEquipment() {
        EquipmentTypes[] types = EquipmentTypes.values();
        int index = random.nextInt(types.length);
        return createEquipment(types[index]);
    }
}