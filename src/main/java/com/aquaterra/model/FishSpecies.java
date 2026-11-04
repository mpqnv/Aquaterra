package com.aquaterra.model;

public enum FishSpecies {
    GOLDFISH("Goldfish", 10.0, "goldfish.png"),
    SEAHORSE("Sea Horse", 5.0, "tetra.png"),
    ANGELFISH("Angelfish", 25.0, "angelfish.png"),
    GUPPY("Guppy", 3.0, "guppy.png"),
    BETTA("Betta Fish", 15.0, "betta.png"),
    MOLLY("Molly", 6.0, "molly.png"),
    PLECO("Pleco", 30.0, "pleco.png"),
    OSCAR("Oscar", 45.0, "oscar.png"),
    DISCUS("Discus", 60.0, "discus.png"),
    SHARK("Mini Shark", 100.0, "shark.png");

    private final String speciesName;
    private final double price;
    private final String spritePath;
}
