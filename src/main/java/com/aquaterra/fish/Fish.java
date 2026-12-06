package com.aquaterra.fish;

import com.aquaterra.product.Product;

/**
 * A purchasable fish with a species and mutable care state.
 *
 * The same fish instance can be held by the player's inventory while placed in the Aquarium.
 */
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
        this.hunger = 100.0;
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
        // limit health to between 0 - 100
        this.health = Math.max(0, Math.min(100, health));
    }

    public void setHunger(double hunger) {
        // limit hunger to between 0 - 100
        this.hunger = Math.max(0, Math.min(100, hunger));
    }

}