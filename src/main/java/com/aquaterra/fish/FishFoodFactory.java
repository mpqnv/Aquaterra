package com.aquaterra.fish;

import java.util.UUID;

/** Creates fish food products with unique identifiers. */
public class FishFoodFactory {
    /**
     * Creates the standard fish food product.
     *
     * @return fish food with a unique identifier
     */
    public static FishFood createFishFood() {
        String id = UUID.randomUUID().toString();
        return new FishFood(id, 5.0, 10);
    }
}