package com.aquaterra.model;
import java.util.Random;

import java.util.UUID;

public class FishFactory {

    private static final Random random = new Random();

    public static Fish createRandomFish() {
        FishSpecies[] species = FishSpecies.values();
        int index = random.nextInt(species.length);
        FishSpecies randomSpecies = species[index];
        // Generate a new UUID per fish so each created product gets a distinct ID.
        String id = UUID.randomUUID().toString();

        return new Fish(id, randomSpecies);
    }
}