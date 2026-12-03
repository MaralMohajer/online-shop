package org.example.model;

/**
 * Lifecycle status of an order.
 *
 * <p>A failed payment is not an order status: the order stays in
 * {@link #PENDING_PAYMENT} so that it can be paid again.
 */
public enum OrderStatus {
    PENDING_PAYMENT,
    PAID
}
