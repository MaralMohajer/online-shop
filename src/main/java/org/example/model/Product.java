package org.example.model;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * A product in the shop catalogue.
 *
 * <p>Stock never becomes negative. An inactive product stays in the catalogue for past
 * orders but cannot be bought. Each customer has at most one rating per product; a new
 * rating from the same customer replaces the old one.
 */
public class Product {

    private static final double NO_RATING = 0.0;

    private final String id;
    private String name;
    private String description;
    private String brand;
    private Money price;
    private int stock;
    private Category category;
    private List<String> imageUrls;
    private boolean active;
    private final LocalDateTime createdAt;
    private int soldCount;
    private final Map<String, Rating> ratingsByCustomer;

    /**
     * Creates an active product.
     *
     * @param details      the product information
     * @param initialStock the number of units in stock
     * @throws IllegalArgumentException if the details are missing or the stock is negative
     */
    public Product(ProductDetails details, int initialStock) {
        if (initialStock < 0) {
            throw new IllegalArgumentException(
                    "Initial stock must not be negative, but was " + initialStock);
        }
        this.id = UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
        this.ratingsByCustomer = new HashMap<>();
        this.stock = initialStock;
        this.active = true;
        applyDetails(details);
    }

    /**
     * Replaces the product information. Stock, ratings and sales are kept.
     *
     * @param details the new product information
     * @throws IllegalArgumentException if the details are missing
     */
    public void updateDetails(ProductDetails details) {
        applyDetails(details);
    }

    /**
     * Increases or decreases the stock. On failure the stock is left unchanged.
     *
     * @param delta the change; positive to add, negative to remove
     * @throws IllegalArgumentException if the delta is zero or would make the stock negative
     */
    public void changeStock(int delta) {
        if (delta == 0) {
            throw new IllegalArgumentException("Stock change must not be zero.");
        }
        long updatedStock = (long) stock + delta;
        if (updatedStock < 0 || updatedStock > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Stock change is outside the valid range. "
                    + "Stock was not changed.");
        }
        stock = (int) updatedStock;
    }

    /**
     * Removes sold units from stock after a successful payment.
     *
     * @param quantity the number of units sold
     * @throws IllegalStateException if the product is inactive or does not have enough stock
     */
    public void sell(Quantity quantity) {
        requirePurchasable();
        if (!hasStockFor(quantity)) {
            throw new IllegalStateException("Not enough stock of " + name + ": requested "
                    + quantity.value() + ", available " + stock + ".");
        }
        stock -= quantity.value();
        soldCount += quantity.value();
    }

    /**
     * Tells whether the stock covers a quantity.
     *
     * @param quantity the requested number of units
     * @return true if at least that many units are in stock
     */
    public boolean hasStockFor(Quantity quantity) {
        return quantity.value() <= stock;
    }

    /**
     * Tells whether customers can buy this product: it is active and in stock.
     *
     * @return true if the product can be bought
     */
    public boolean isPurchasable() {
        return active && stock > 0;
    }

    /**
     * Deactivates the product so it can no longer be bought.
     */
    public void deactivate() {
        this.active = false;
    }

    /**
     * Activates the product again.
     */
    public void activate() {
        this.active = true;
    }

    /**
     * Records a customer's rating, replacing that customer's previous rating if any.
     *
     * @param customerId the id of the rating customer
     * @param rating     the rating
     * @throws IllegalArgumentException if the customer id or rating is missing
     */
    public void addRating(String customerId, Rating rating) {
        if (customerId == null || rating == null) {
            throw new IllegalArgumentException("Rating needs a customer and a score.");
        }
        ratingsByCustomer.put(customerId, rating);
    }

    /**
     * Returns the average of all ratings, or zero when there are none.
     *
     * @return the average rating
     */
    public double averageRating() {
        return ratingsByCustomer.values().stream()
                .mapToInt(Rating::value)
                .average()
                .orElse(NO_RATING);
    }

    /**
     * Tells whether the product name, description or brand contains a search text,
     * ignoring case.
     *
     * @param query the search text
     * @return true if the product matches
     */
    public boolean matchesSearch(String query) {
        String needle = query.trim().toLowerCase(Locale.ROOT);
        return containsIgnoringCase(name, needle)
                || containsIgnoringCase(description, needle)
                || containsIgnoringCase(brand, needle);
    }

    /**
     * Tells whether the product meets every criterion of a filter.
     *
     * @param filter the filter; null criteria are ignored
     * @return true if the product matches all criteria
     */
    public boolean matches(ProductFilter filter) {
        return matchesCategory(filter.categoryId())
                && matchesPriceRange(filter.minPrice(), filter.maxPrice())
                && matchesBrand(filter.brand())
                && matchesMinRating(filter.minRating())
                && (!filter.inStockOnly() || stock > 0);
    }

    /**
     * Returns the product id.
     *
     * @return the id
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the product name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the product description.
     *
     * @return the description; empty if none was given
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the brand.
     *
     * @return the brand
     */
    public String getBrand() {
        return brand;
    }

    /**
     * Returns the current unit price.
     *
     * @return the price
     */
    public Money getPrice() {
        return price;
    }

    /**
     * Returns the number of units in stock.
     *
     * @return the stock
     */
    public int getStock() {
        return stock;
    }

    /**
     * Returns the product's category.
     *
     * @return the category
     */
    public Category getCategory() {
        return category;
    }

    /**
     * Returns the image links.
     *
     * @return an unmodifiable list of image URLs
     */
    public List<String> getImageUrls() {
        return List.copyOf(imageUrls);
    }

    /**
     * Tells whether the product is active.
     *
     * @return true if active
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Returns when the product was created.
     *
     * @return the creation time
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Returns the number of units sold so far.
     *
     * @return the sold count
     */
    public int getSoldCount() {
        return soldCount;
    }

    /**
     * Returns how many customers have rated the product.
     *
     * @return the number of ratings
     */
    public int getRatingCount() {
        return ratingsByCustomer.size();
    }

    private void applyDetails(ProductDetails details) {
        if (details == null) {
            throw new IllegalArgumentException("Product details must not be empty.");
        }
        this.name = details.name();
        this.description = details.description();
        this.brand = details.brand();
        this.price = details.price();
        this.category = details.category();
        this.imageUrls = details.imageUrls();
    }

    private void requirePurchasable() {
        if (!isPurchasable()) {
            throw new IllegalStateException(
                    "Product " + name + " is not available for purchase.");
        }
    }

    private boolean matchesCategory(String categoryId) {
        return categoryId == null || categoryId.equals(category.getId());
    }

    private boolean matchesPriceRange(Money minPrice, Money maxPrice) {
        boolean aboveMin = minPrice == null || !minPrice.isGreaterThan(price);
        boolean belowMax = maxPrice == null || !price.isGreaterThan(maxPrice);
        return aboveMin && belowMax;
    }

    private boolean matchesBrand(String wantedBrand) {
        return wantedBrand == null || brand.equalsIgnoreCase(wantedBrand.trim());
    }

    private boolean matchesMinRating(Rating minRating) {
        return minRating == null || averageRating() >= minRating.value();
    }

    private static boolean containsIgnoringCase(String text, String lowerCaseNeedle) {
        return text.toLowerCase(Locale.ROOT).contains(lowerCaseNeedle);
    }
}
