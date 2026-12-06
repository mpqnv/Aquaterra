package com.aquaterra.fish;
import java.util.Random;

import java.util.UUID;

/** Creates fish with randomly selected species and unique IDs. */
public class FishFactory {

    private static final Random random = new Random();

    /** Returns a fish whose species is selected randomly from FishSpecies. */
    public static Fish createRandomFish() {
        FishSpecies[] species = FishSpecies.values();
        int index = random.nextInt(species.length);
        FishSpecies randomSpecies = species[index];
        String id = UUID.randomUUID().toString();

        return new Fish(id, randomSpecies);
    }
}