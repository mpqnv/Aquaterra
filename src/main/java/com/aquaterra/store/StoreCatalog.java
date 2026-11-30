package com.aquaterra.store;

import com.aquaterra.model.Aquarium;
import com.aquaterra.model.Equipment;
import com.aquaterra.model.EquipmentFactory;
import com.aquaterra.model.EquipmentTypes;
import com.aquaterra.model.Fish;
import com.aquaterra.model.FishSpecies;

public class StoreCatalog {

    public static Store createDefaultStore() {
        Store store = new Store();

        Fish defaultFish = new Fish("fish_1", FishSpecies.GOLDFISH);
        Equipment defaultFishnet = EquipmentFactory.createEquipment(EquipmentTypes.BASIC_FILTER);

        store.addProduct(defaultFish);
        store.addProduct(defaultFishnet);

        return store;
    }
}