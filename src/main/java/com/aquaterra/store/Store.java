package com.aquaterra.store;

import com.aquaterra.product.Product;

import java.util.ArrayList;

/** A simple product collection that rejects duplicate product IDs. */
public class Store {
    private ArrayList<Product> products = new ArrayList<>();


    public void addProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("product is not properly defined");
        }
        for (Product existingProduct : products) {
            if (existingProduct.getId().equals(product.getId())) {
                throw new IllegalArgumentException("Duplicate product ID");
            }
        }
        products.add(product);
    }

    public Product getProductByID(String id) {
        for (Product product: products) {
            if (id.equals(product.getId())) {
                return product;
            }
        }
        return null;
    }

}
