package com.aquaterra.store;

import com.aquaterra.model.Aquarium;
import com.aquaterra.model.Equipment;
import com.aquaterra.model.Fish;
import com.aquaterra.model.FishSpecies;

public class StoreCatalog {

    public static Store createDefaultStore() {
        Store store = new Store();

        Fish defaultFish = new Fish("fish_1", FishSpecies.GOLDFISH);
        Aquarium defaultAquarium = new Aquarium("aq_1", 50);
        Equipment defaultFishnet = new Equipment("eq_1", "Filter", "Mechanical");

        store.addProduct(defaultFish);
        store.addProduct(defaultAquarium);
        store.addProduct(defaultFishnet);


        return store;

    }

}
