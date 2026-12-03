package org.example.model;

/**
 * A positive number of units of one product.
 *
 * @param value the number of units; always greater than zero
 */
public record Quantity(int value) {

    /**
     * Validates that the quantity is positive.
     *
     * @throws IllegalArgumentException if the value is zero or negative
     */
    public Quantity {
        if (value <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1, but was " + value);
        }
    }

    /**
     * Returns the sum of this quantity and another one.
     *
     * @param other the quantity to add
     * @return a new quantity equal to this plus {@code other}
     */
    public Quantity plus(Quantity other) {
        return new Quantity(value + other.value);
    }
}
