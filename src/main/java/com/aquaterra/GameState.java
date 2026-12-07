package com.aquaterra;

import com.aquaterra.model.Aquarium;
import com.aquaterra.model.Inventory;
import com.aquaterra.store.StoreService;
import com.aquaterra.fish.Fish;

/** Holds the shared game objects so every screen uses the same instances. */
public class GameState {
    private final Inventory inventory;
    private final Aquarium aquarium = new Aquarium();
    private final StoreService store = new StoreService();

    public GameState() {
        this(new Inventory(15, 5));
    }

    GameState(Inventory inventory) {
        this.inventory = inventory;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public Aquarium getAquarium() {
        return aquarium;
    }

    public StoreService getStore() {
        return store;
    }

    public boolean hasRequiredEquipment(Fish fish) {
        return fish.getSpecies().getReqEquipment()
                .map(aquarium::checkForEquipment)
                .orElse(true);
    }

    /**
     * Coin bonus for a fish whose required equipment (or a higher tier of the same
     * slot) is installed. Scales with the fish's coin value, so a shark earns far
     * more than a goldfish. Returns 0 when the equipment is missing.
     */
    public double getEquipmentBonus(Fish fish) {
        return fish.getSpecies().getReqEquipment()
                .flatMap(required -> aquarium.getInstalledEquipment().stream()
                        .filter(e -> e.getSlot() == required.getSlot() && e.getTier() >= required.getTier())
                        .findFirst())
                .map(installed -> fish.getPrice() * installed.getCoinModifier())
                .orElse(0.0);
    }

    public void removeDeadFish(Fish fish) {
        if (fish.getHealth() <= 0) {
            aquarium.removeFish(fish);
            inventory.removeFish(fish);
            store.removeProduct(fish);
        }
    }
}
