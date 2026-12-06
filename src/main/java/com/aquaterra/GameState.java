package com.aquaterra;

import com.aquaterra.aquarium.Aquarium;
import com.aquaterra.inventory.Inventory;
import com.aquaterra.store.StoreService;
import com.aquaterra.fish.Fish;

/** Holds the shared game objects so every screen uses the same instances. */
public class GameState {
    private final Inventory inventory = new Inventory(100, 5);
    private final Aquarium aquarium = new Aquarium();
    private final StoreService store = new StoreService();

    public Inventory getInventory() {
        return inventory;
    }

    public Aquarium getAquarium() {
        return aquarium;
    }

    public StoreService getStore() {
        return store;
    }

    public void removeDeadFish(Fish fish) {
        if (fish.getHealth() <= 0) {
            aquarium.removeFish(fish);
            inventory.removeFish(fish);
            store.removeProduct(fish);
        }
    }
}
