package org.example.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * A text review a customer wrote about a product.
 *
 * <p>Whether the author bought the product is checked by the review service, because a
 * review does not know about orders.
 */
public class Review {

    /** The longest allowed review text, in characters. */
    public static final int MAX_TEXT_LENGTH = 500;

    private final String id;
    private final String productId;
    private final String authorId;
    private final String text;
    private final LocalDateTime createdAt;

    /**
     * Creates a review.
     *
     * @param productId the reviewed product
     * @param authorId  the customer who wrote it
     * @param text      the review text
     * @throws IllegalArgumentException if the text is empty or longer than
     *     {@link #MAX_TEXT_LENGTH}, or an id is missing
     */
    public Review(String productId, String authorId, String text) {
        if (productId == null || authorId == null) {
            throw new IllegalArgumentException("Review needs a product and an author.");
        }
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Review text must not be empty.");
        }
        String trimmedText = text.trim();
        if (trimmedText.length() > MAX_TEXT_LENGTH) {
            throw new IllegalArgumentException("Review text must be at most "
                    + MAX_TEXT_LENGTH + " characters, but was " + trimmedText.length() + ".");
        }
        this.id = UUID.randomUUID().toString();
        this.productId = productId;
        this.authorId = authorId;
        this.text = trimmedText;
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Returns the review id.
     *
     * @return the id
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the id of the reviewed product.
     *
     * @return the product id
     */
    public String getProductId() {
        return productId;
    }

    /**
     * Returns the id of the author.
     *
     * @return the author id
     */
    public String getAuthorId() {
        return authorId;
    }

    /**
     * Returns the review text.
     *
     * @return the text
     */
    public String getText() {
        return text;
    }

    /**
     * Returns when the review was written.
     *
     * @return the creation time
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
