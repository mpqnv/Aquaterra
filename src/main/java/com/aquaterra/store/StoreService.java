package com.aquaterra.store;

import com.aquaterra.model.Inventory;
import com.aquaterra.model.Product;

public class StoreService {

    public Product buyProduct(double balance, Inventory inventory, Product product) {
        if (inventory == null || product == null) {
            return null;
        }
        if (balance < product.getPrice()) {
            return null;
        }
        inventory.addProduct(product);
        return product;
    }
}
