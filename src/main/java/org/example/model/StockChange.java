package org.example.model;

import java.time.LocalDateTime;

/**
 * A record of one stock change made by an admin.
 *
 * @param productId  the product whose stock changed
 * @param delta      the change; positive to add stock, negative to remove it
 * @param stockAfter the stock after the change
 * @param changedBy  the id of the admin who made the change
 * @param changedAt  when the change happened
 */
public record StockChange(String productId, int delta, int stockAfter, String changedBy,
                          LocalDateTime changedAt) {

    /**
     * Validates the record.
     *
     * @throws IllegalArgumentException if the delta is zero, the stock is negative or a field
     *     is missing
     */
    public StockChange {
        if (delta == 0) {
            throw new IllegalArgumentException("Stock change must not be zero.");
        }
        if (stockAfter < 0) {
            throw new IllegalArgumentException("Stock must not be negative.");
        }
        if (productId == null || changedBy == null || changedAt == null) {
            throw new IllegalArgumentException("Stock change must have all of its fields.");
        }
    }
}
