package com.aquaterra;

import com.aquaterra.model.Aquarium;
import com.aquaterra.model.Inventory;
import com.aquaterra.store.StoreService;

/** Holds the shared game objects so every screen uses the same instances. */
public class GameState {
    private final Inventory inventory = new Inventory(100, 5);
    private final Aquarium aquarium = new Aquarium(8);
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
}
