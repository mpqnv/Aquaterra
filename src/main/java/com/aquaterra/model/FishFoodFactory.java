package com.aquaterra.model;
import java.util.UUID;

public class FishFoodFactory {
    public static FishFood createFishFood() {
        String id = UUID.randomUUID().toString();
        return new FishFood(id, 5.0, 10);
    }
}