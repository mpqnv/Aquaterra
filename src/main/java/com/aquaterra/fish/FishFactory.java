package com.aquaterra.fish;

import java.util.Random;

import java.util.UUID;

/** Creates fish using random species or predefined factory methods. */
public class FishFactory {

    private static final Random random = new Random();

    /**
     * Creates a fish of a randomly selected species.
     *
     * @return the newly created fish
     */
    public static Fish createRandomFish() {
        FishSpecies[] species = FishSpecies.values();
        int index = random.nextInt(species.length);
        FishSpecies randomSpecies = species[index];
        String id = UUID.randomUUID().toString();

        return new Fish(id, randomSpecies);
    }
}