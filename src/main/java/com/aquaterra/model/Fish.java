package com.aquaterra.model;

public class Fish extends Product {
    private FishSpecies species;
    private String name;
    private boolean inAquarium;
    private double health;
    private double hunger;

    public Fish(String id, FishSpecies species) {
        super(id, 0.0);
        initFish(species);
    }

    public Fish(String id, FishSpecies species, double price) {
        super(id, price);
        initFish(species);
    }

    private void initFish(FishSpecies species) {
        if (species == null) {
            throw new IllegalArgumentException("Species cannot be null");
        }
        this.species = species;
        this.inAquarium = false;
        this.name = species.getSpeciesName();
        this.health = 100.0;
        this.hunger = 0.0;
    }

    public FishSpecies getSpecies() {
        return species;
    }

    public String getName() {
        return name;
    }

    public double getHealth() {
        return health;
    }

    public double getHunger() {
        return hunger;
    }

    public boolean getInAquarium() {
        return inAquarium;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setInAquarium(boolean inAquarium) {
        this.inAquarium = inAquarium;
    }

    public void setHealth(double health) {
        if (!Double.isFinite(health)) {
            throw new IllegalArgumentException("Health must be finite");
        }
        this.health = Math.max(0.0, Math.min(100.0, health));
    }

    public void setHunger(double hunger) {
        if (!Double.isFinite(hunger)) {
            throw new IllegalArgumentException("Hunger must be finite");
        }
        this.hunger = Math.max(0.0, Math.min(100.0, hunger));
    }

}