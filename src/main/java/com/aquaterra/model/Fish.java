package com.aquaterra.model;

public class Fish extends Product {
    private FishSpecies species;
    private String name;
    private boolean inAquarium;
    private double health;
    private double hunger;

    public Fish(String id, FishSpecies species) {
        super(id, species.getPrice());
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
        if (health <= 100 && health >= 0) {
            this.health = health;
        }
    }

    public void setHunger(double hunger) {
        if (hunger > 0 || hunger < 100) {
            this.hunger = hunger;
        }
    }

}