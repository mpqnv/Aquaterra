package com.aquaterra.equipment;

import java.util.Random;
import java.util.UUID;

/** Creates identified equipment products from equipment types. */
public class EquipmentFactory {

    private static final Random random = new Random();

    /** Creates equipment of the given type with a newly generated ID. */
    public static Equipment createEquipment(EquipmentTypes type) {
        if (type == null) {
            throw new IllegalArgumentException("Equipment type cannot be null");
        }
        String id = UUID.randomUUID().toString();
        return new Equipment(id, type);
    }

    /** Creates equipment with a randomly selected type and a newly generated ID. */
    public static Equipment createRandomEquipment() {
        EquipmentTypes[] types = EquipmentTypes.values();
        int index = random.nextInt(types.length);
        return createEquipment(types[index]);
    }
}