package org.example.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.example.model.Product;
import org.example.model.Rating;
import org.example.model.Review;

/**
 * Stores reviews and ratings. Only customers who paid for a product can review or rate it.
 */
public class ReviewService {

    private final ProductService productService;
    private final OrderService orderService;
    private final Map<String, Review> reviews;

    /**
     * Creates the service.
     *
     * @param productService finds the reviewed products
     * @param orderService   tells whether a customer bought a product
     */
    public ReviewService(ProductService productService, OrderService orderService) {
        this.productService = productService;
        this.orderService = orderService;
        this.reviews = new LinkedHashMap<>();
    }

    /**
     * Saves a text review.
     *
     * @param customerId the author's id
     * @param productId  the product id
     * @param text       the review text
     * @return the saved review
     * @throws IllegalArgumentException if the product is not found or the text is invalid
     * @throws IllegalStateException    if the customer has not bought the product
     */
    public Review submitReview(String customerId, String productId, String text) {
        // Report an unknown product before the purchase check gives a misleading message.
        productService.getProduct(productId);
        requirePurchased(customerId, productId);
        Review review = new Review(productId, customerId, text);
        reviews.put(review.getId(), review);
        return review;
    }

    /**
     * Saves a rating. A new rating from the same customer replaces their previous one.
     *
     * @param customerId the customer's id
     * @param productId  the product id
     * @param rating     the rating
     * @throws IllegalArgumentException if the product is not found
     * @throws IllegalStateException    if the customer has not bought the product
     */
    public void rateProduct(String customerId, String productId, Rating rating) {
        Product product = productService.getProduct(productId);
        requirePurchased(customerId, productId);
        product.addRating(customerId, rating);
    }

    /**
     * Returns the reviews of a product, oldest first.
     *
     * @param productId the product id
     * @return an unmodifiable list of reviews; empty if there are none
     * @throws IllegalArgumentException if the product is not found
     */
    public List<Review> listReviews(String productId) {
        // An unknown product is an error, not a product without reviews.
        productService.getProduct(productId);
        return reviews.values().stream()
                .filter(review -> review.getProductId().equals(productId))
                .toList();
    }

    private void requirePurchased(String customerId, String productId) {
        if (!orderService.hasPurchased(customerId, productId)) {
            throw new IllegalStateException(
                    "You can only review or rate products you have bought and paid for.");
        }
    }
}
