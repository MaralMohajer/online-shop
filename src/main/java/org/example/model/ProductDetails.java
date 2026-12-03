package org.example.model;

import java.util.List;

/**
 * The product information an admin enters when creating or editing a product.
 *
 * @param name        the product name; never empty
 * @param description a free-text description; empty if not given
 * @param brand       the brand; never empty
 * @param price       the unit price
 * @param category    the category the product belongs to
 * @param imageUrls   links to product images; an unmodifiable copy
 */
public record ProductDetails(String name, String description, String brand, Money price,
                             Category category, List<String> imageUrls) {

    /**
     * Validates the details and copies the image list.
     *
     * @throws IllegalArgumentException if the name, brand, price or category is missing
     */
    public ProductDetails {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name must not be empty.");
        }
        if (brand == null || brand.isBlank()) {
            throw new IllegalArgumentException("Product brand must not be empty.");
        }
        if (price == null) {
            throw new IllegalArgumentException("Product price must not be empty.");
        }
        if (category == null) {
            throw new IllegalArgumentException("Product must have a category.");
        }
        name = name.trim();
        brand = brand.trim();
        description = description == null ? "" : description.trim();
        imageUrls = imageUrls == null ? List.of() : List.copyOf(imageUrls);
    }
}
