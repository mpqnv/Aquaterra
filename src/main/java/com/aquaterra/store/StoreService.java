package com.aquaterra.store;

import com.aquaterra.model.Inventory;
import com.aquaterra.model.Product;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class StoreService {

    private final List<Product> catalog = new ArrayList<>();

    public Product buyProduct(Inventory inventory, Product product) {
        if (inventory == null || product == null) {
            return null;
        }
        if (inventory.getMoney() < product.getPrice()) {
            return null;
        }
        inventory.addProduct(product);
        inventory.setMoney(inventory.getMoney() - product.getPrice());
        return product;
    }

    /**
     * Returns an unmodifiable view of all items available in the store.
     */
    public List<Product> getAvailableProducts() {
        return Collections.unmodifiableList(catalog);
    }

}
