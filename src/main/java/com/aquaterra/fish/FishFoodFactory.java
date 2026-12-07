package com.aquaterra.fish;

import java.util.UUID;

/** Creates fish food products with unique identifiers. */
public class FishFoodFactory {
    public static FishFood createFishFood() {
        String id = UUID.randomUUID().toString();
        return new FishFood(id, 5.0, 10);
    }
}