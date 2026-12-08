package com.aquaterra.store;

import com.aquaterra.model.Equipment;
import com.aquaterra.model.EquipmentFactory;
import com.aquaterra.model.EquipmentTypes;
import com.aquaterra.fish.Fish;
import com.aquaterra.fish.FishSpecies;

/** Creates the store instance containing the game's default catalog. */
public class StoreCatalog {

    /**
     * Creates a store populated with the default fish and equipment.
     *
     * @return the default store
     */
    public static Store createDefaultStore() {
        Store store = new Store();

        Fish defaultFish = new Fish("fish_1", FishSpecies.GOLDFISH);
        Equipment defaultFishnet = EquipmentFactory.createEquipment(EquipmentTypes.BASIC_FILTER);

        store.addProduct(defaultFish);
        store.addProduct(defaultFishnet);

        return store;
    }
}