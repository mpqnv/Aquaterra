package com.aquaterra.model;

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
        if (speciesName == null || speciesName.isBlank()) {
            throw new IllegalArgumentException("Species name cannot be blank");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        if (avatarPath == null || avatarPath.isBlank()) {
            throw new IllegalArgumentException("Avatar path cannot be blank");
        }
        this.speciesName = speciesName;
        this.price = price;
        this.avatarPath = avatarPath;
    }

    public String getSpeciesName() {
        return speciesName;
    }

    public double getPrice() {
        return price;
    }

    public String getAvatarPath() {
        return avatarPath;
    }
}