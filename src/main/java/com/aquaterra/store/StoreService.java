package com.aquaterra.store;

import com.aquaterra.model.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class StoreService {

    private List<Product> catalog = new ArrayList<>();

    public StoreService() {
        populate();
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
        catalog.remove(product); // if a fish or equipment is bought, it shouldn't be able to be bought twice
        return product;
    }

    private void populate() {
        for (int i = 0; i < 3; i++) {
            catalog.add(FishFactory.createRandomFish());
        }
        for (int i = 0; i < 2; i++) {
            catalog.add(EquipmentFactory.createRandomEquipment());
        }
        catalog.add(FishFoodFactory.createFishFood());
    }

    public void resetStore() {
        List<Product> newCatalog = new ArrayList<>();
        catalog = newCatalog;
        populate();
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
