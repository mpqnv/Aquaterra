package com.aquaterra.model;
import java.util.Random;

public class FishFactory {

    private static final Random random = new Random();

    public static Fish createRandomFish() {

        FishSpecies[] species = FishSpecies.values();

        int index = random.nextInt(species.length);

        FishSpecies randomSpecies = species[index];

        return new Fish("fish_id", randomSpecies);
    }
}