package com.aquaterra.store;

import com.aquaterra.fish.FishFactory;
import com.aquaterra.fish.FishFood;
import com.aquaterra.fish.FishFoodFactory;
import com.aquaterra.model.Inventory;
import com.aquaterra.model.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Controls store inventory, restocking, and product purchases. */
public class StoreService {
    // the shop restocks itself every RESTOCK_INTERVAL seconds
    public static final int RESTOCK_INTERVAL = 10;

    private List<Product> catalog = new ArrayList<>();
    private int secondsUntilRestock = RESTOCK_INTERVAL;

    public StoreService() {
        populate(null);
    }

    public void tick(Inventory inventory) {
        secondsUntilRestock--;
        if (secondsUntilRestock <= 0) {
            resetStore(inventory);
        }
    }

    public int getSecondsUntilRestock() {
        return secondsUntilRestock;
    }

    public Product buyProduct(Inventory inventory, Product product) {
        if (inventory == null || product == null || !catalog.contains(product)) {
            return null;
        }
        if (inventory.getMoney() < product.getPrice()) {
            return null;
        }
        if (!inventory.addProduct(product)) {
            return null; // if the item isn't added then they shouldn't be charged
        }
        inventory.setMoney(inventory.getMoney() - product.getPrice());
        if (!(product instanceof FishFood)) {
            catalog.remove(product); // if a fish or equipment is bought, it shouldn't be able to be bought twice
        }
        if (product instanceof Equipment eq) {
            EquipmentTypes next = eq.getEquipmentType().getNextTier();
            if (next != null) {
                addToCatalog(EquipmentFactory.createEquipment(next));
            }
        }
        return product;
    }

    private void populate(Inventory inventory) {
        for (int i = 0; i < 3; i++) {
            addToCatalog(FishFactory.createRandomFish());
        }
        for (EquipmentTypes.Slot slot : EquipmentTypes.Slot.values()) {
            EquipmentTypes next = nextTierFor(slot, inventory);
            if (next != null) {
                addToCatalog(EquipmentFactory.createEquipment(next));
            }
        }
        addToCatalog(FishFoodFactory.createFishFood());
    }

    private EquipmentTypes nextTierFor(EquipmentTypes.Slot slot, Inventory inventory) {
        EquipmentTypes current = (inventory == null) ? null : inventory.getInstalled(slot);
        return (current == null) ? EquipmentTypes.find(slot, 1) : current.getNextTier();
    }

    private boolean addToCatalog(Product product) {
        for (Product existing : catalog) {
            if (existing.getId().equals(product.getId())) {
                return false;
            }
            if (existing instanceof Equipment e1 && product instanceof Equipment e2
                    && e1.getEquipmentType() == e2.getEquipmentType()) {
                return false;
            }
            if (existing instanceof FishFood && product instanceof FishFood) {
                return false; // only one fish food listing at a time
            }
        }
        return catalog.add(product);
    }

    public void resetStore(Inventory inventory) {
        catalog = new ArrayList<>();
        populate(inventory);
        secondsUntilRestock = RESTOCK_INTERVAL;
    }

    /**
     * Returns an unmodifiable view of all items available in the store.
     */
    public List<Product> getAvailableProducts() {
        return Collections.unmodifiableList(catalog);
    }

    public boolean removeProduct(Product product) {
        return catalog.remove(product);
    }

}