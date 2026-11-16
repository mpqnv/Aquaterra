package com.aquaterra.model;

import com.aquaterra.model.Product;

public class Fish extends Product  {
    private FishSpecies species;
    private String name;
    private boolean inAquarium;
    private double health;
    private double hunger;

    public Fish(String id, FishSpecies species) {
        super(id);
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
    public boolean getInAquarium(){
        return inAquarium;
    }
    public void setName(String name) {
        this.name = name;
    }
}