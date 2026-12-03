package org.example.model;

/**
 * A snapshot of one product at the moment of purchase.
 *
 * <p>Name and price are copied, so later edits to the product or its deactivation do not
 * change past orders.
 *
 * @param productId   the purchased product's id
 * @param productName the product name at purchase time
 * @param unitPrice   the unit price at purchase time
 * @param quantity    the number of units bought
 */
public record OrderItem(String productId, String productName, Money unitPrice,
                        Quantity quantity) {

    /**
     * Validates that no part of the snapshot is missing.
     *
     * @throws IllegalArgumentException if any component is missing
     */
    public OrderItem {
        if (productId == null || productName == null || unitPrice == null
                || quantity == null) {
            throw new IllegalArgumentException("Order item must have all of its fields.");
        }
    }

    /**
     * Takes a snapshot of a cart line using the product's current name and price.
     *
     * @param item the cart line to copy
     * @return the order item
     */
    public static OrderItem from(CartItem item) {
        Product product = item.product();
        return new OrderItem(product.getId(), product.getName(), product.getPrice(),
                item.quantity());
    }

    /**
     * Returns the total price of this line.
     *
     * @return the unit price times the quantity
     */
    public Money lineTotal() {
        return unitPrice.multiply(quantity);
    }
}
