package com.aquaterra.fish;

import com.aquaterra.model.Product;

/** Represents a fish in the aquarium, including its species, condition, and inventory status. */
public class Fish extends Product {
    private FishSpecies species;
    private String name;
    private boolean inAquarium;
    private double health;
    private double hunger;

    /**
     * Creates a fish of the specified species with its default name and condition.
     *
     * @param id unique product identifier
     * @param species fish species
     * @throws IllegalArgumentException if species is null
     */
    public Fish(String id, FishSpecies species) {
        if (species == null) {
            throw new IllegalArgumentException("Species cannot be null");
        }
        super(id, species.getPrice());
        initFish(species);
    }

    private void initFish(FishSpecies species) {
        this.species = species;
        this.inAquarium = false;
        this.name = species.getSpeciesName();
        this.health = 100.0;
        this.hunger = 100.0;
    }

    public FishSpecies getSpecies() {
        return species;
    }

    public String getName() {
        return name;
    }

    /**
     * @return health from 0 to 100
     */
    public double getHealth() {
        return health;
    }

    /**
     * @return hunger from 0 to 100
     */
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

    /**
     * Sets health, limiting value to the range 0 through 100.
     */
    public void setHealth(double health) {
        // limit health to between 0 - 100
        this.health = Math.max(0, Math.min(100, health));
    }

    /**
     * Sets hunger, limiting value to the range 0 through 100.
     */
    public void setHunger(double hunger) {
        // limit hunger to between 0 - 100
        this.hunger = Math.max(0, Math.min(100, hunger));
    }

}