package com.aquaterra.food;
import java.util.UUID;

/** Creates the standard fish-food product sold by the store. */
public class FishFoodFactory {
    /** Returns a food product with a new ID, a price of 5, and 10 units. */
    public static FishFood createFishFood() {
        String id = UUID.randomUUID().toString();
        return new FishFood(id, 5.0, 10);
    }
}