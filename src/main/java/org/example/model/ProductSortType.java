package org.example.model;

import java.util.Comparator;

/**
 * The sort orders a customer can choose for a product list.
 */
public enum ProductSortType {
    CHEAPEST,
    MOST_EXPENSIVE,
    NEWEST,
    MOST_POPULAR,
    TOP_RATED;

    /**
     * Returns the comparator that orders products for this sort type.
     *
     * @return a comparator placing the preferred products first
     */
    public Comparator<Product> comparator() {
        return switch (this) {
            case CHEAPEST -> Comparator.comparing(Product::getPrice);
            case MOST_EXPENSIVE -> Comparator.comparing(Product::getPrice).reversed();
            case NEWEST -> Comparator.comparing(Product::getCreatedAt).reversed();
            case MOST_POPULAR -> Comparator.comparingInt(Product::getSoldCount).reversed();
            case TOP_RATED -> Comparator.comparingDouble(Product::averageRating).reversed();
        };
    }
}
