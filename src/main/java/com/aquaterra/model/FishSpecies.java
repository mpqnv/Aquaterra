package com.aquaterra.model;
import java.util.random.RandomGenerator;

public enum FishSpecies {
    GOLDFISH("Goldfish", 10.0, "goldfish.png"),
    SEAHORSE("Sea Horse", 5.0, "seahorse.png"),
    ANGELFISH("Angelfish", 25.0, "angelfish.png"),
    GUPPY("Guppy", 3.0, "guppy.png"),
    BETTA("Betta Fish", 7.0, "betta.png"),
    NEON("Neon Tetra", 3.0, "tetra.png"),
    PLECO("Pleco", 30.0, "pleco.png"),
    CRAB("Crab", 45.0, "crab.png"),
    OCTOPUS("Octopus", 60.0, "octopus.png"),
    SHARK("Mini Shark", 100.0, "shark.png"),
    CLOWNFISH("Clownfish", 25.0, "clownfish.png");

    private final String speciesName;
    private final double price;
    private final String avatarPath;

     FishSpecies(String speciesName, double price, String avatarPath) {
        this.speciesName = speciesName;
        this.price = price;
        this.avatarPath = avatarPath;
    }

    public String getSpeciesName(){
         return speciesName;
    }
    public double price(){
         return price;
    }
    public String getAvatarPath ()  {
         return avatarPath;
    }


}
