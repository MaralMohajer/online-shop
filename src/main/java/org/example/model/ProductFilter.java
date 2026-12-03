package org.example.model;

/**
 * Criteria for filtering products. A null criterion means "no limit".
 *
 * @param categoryId  only products of this category, or null
 * @param minPrice    the lowest price, or null
 * @param maxPrice    the highest price, or null
 * @param brand       only this brand (case-insensitive), or null
 * @param minRating   the lowest average rating, or null
 * @param inStockOnly whether to keep only products that have stock
 */
public record ProductFilter(String categoryId, Money minPrice, Money maxPrice, String brand,
                            Rating minRating, boolean inStockOnly) {

    /**
     * Validates that the price range is not reversed.
     *
     * @throws IllegalArgumentException if the minimum price is greater than the maximum
     */
    public ProductFilter {
        if (minPrice != null && maxPrice != null && minPrice.isGreaterThan(maxPrice)) {
            throw new IllegalArgumentException(
                    "Minimum price must not be greater than maximum price.");
        }
    }
}
