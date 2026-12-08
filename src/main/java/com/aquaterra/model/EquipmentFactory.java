package com.aquaterra.model;

import java.util.Random;
import java.util.UUID;

/** Creates equipment products for specified or randomly selected types. */
public class EquipmentFactory {

    private static final Random random = new Random();

    /**
     * Creates equipment of the specified type.
     *
     * @param type type of equipment to create
     * @return the newly created equipment
     * @throws IllegalArgumentException if type is null
     */
    public static Equipment createEquipment(EquipmentTypes type) {
        if (type == null) {
            throw new IllegalArgumentException("Equipment type cannot be null");
        }
        String id = UUID.randomUUID().toString();
        return new Equipment(id, type);
    }

    /**
     * Creates equipment of a randomly selected type.
     *
     * @return the newly created equipment
     */
    public static Equipment createRandomEquipment() {
        EquipmentTypes[] types = EquipmentTypes.values();
        int index = random.nextInt(types.length);
        return createEquipment(types[index]);
    }
}