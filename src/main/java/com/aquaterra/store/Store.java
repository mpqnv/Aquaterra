package com.aquaterra.store;

import com.aquaterra.model.Product;

import java.util.ArrayList;

/** Stores and manages the products available for purchase. */
public class Store {
    private ArrayList<Product> products = new ArrayList<>();

    /**
     * Adds a product unless its identifier is already in the store.
     *
     * @param product product to add
     * @throws IllegalArgumentException if the product is null or has a duplicate identifier
     */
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

    /**
     * Looks up a product by its identifier.
     *
     * @param id identifier to search for
     * @return matching product, or null if none is present
     */
    public Product getProductByID(String id) {
        for (Product product: products) {
            if (id.equals(product.getId())) {
                return product;
            }
        }
        return null;
    }

}
