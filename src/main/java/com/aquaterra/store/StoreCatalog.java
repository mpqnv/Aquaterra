package com.aquaterra.store;

import com.aquaterra.equipment.Equipment;
import com.aquaterra.equipment.EquipmentFactory;
import com.aquaterra.equipment.EquipmentTypes;
import com.aquaterra.fish.Fish;
import com.aquaterra.fish.FishSpecies;

/** Builds a small fixed Store containing sample fish and equipment. */
public class StoreCatalog {

    /** Creates a store with a goldfish and a basic filter. */
    public static Store createDefaultStore() {
        Store store = new Store();

        Fish defaultFish = new Fish("fish_1", FishSpecies.GOLDFISH);
        Equipment defaultFishnet = EquipmentFactory.createEquipment(EquipmentTypes.BASIC_FILTER);

        store.addProduct(defaultFish);
        store.addProduct(defaultFishnet);

        return store;
    }
}