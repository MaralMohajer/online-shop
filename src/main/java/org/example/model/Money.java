package org.example.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * A non-negative amount of money with exactly two decimal places.
 *
 * @param amount the amount; never null or negative
 */
public record Money(BigDecimal amount) implements Comparable<Money> {

    /** An amount of zero. */
    public static final Money ZERO = new Money(BigDecimal.ZERO);

    private static final int SCALE = 2;

    /**
     * Validates the amount and normalizes it to two decimal places.
     *
     * @throws IllegalArgumentException if the amount is null, negative or has more than
     *     two decimal places
     */
    public Money {
        if (amount == null) {
            throw new IllegalArgumentException("Amount must not be empty.");
        }
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Amount must not be negative: " + amount);
        }
        amount = withTwoDecimals(amount);
    }

    /**
     * Parses an amount typed as text, for example {@code "1250.50"}.
     *
     * @param value the text to parse
     * @return the parsed amount
     * @throws IllegalArgumentException if the text is not a valid non-negative amount
     */
    public static Money of(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Amount must not be empty.");
        }
        try {
            return new Money(new BigDecimal(value.trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Amount is not a valid number: " + value, e);
        }
    }

    /**
     * Returns the sum of this amount and another one.
     *
     * @param other the amount to add
     * @return a new amount equal to this plus {@code other}
     */
    public Money add(Money other) {
        return new Money(amount.add(other.amount));
    }

    /**
     * Returns this amount multiplied by a quantity, such as a unit price times a count.
     *
     * @param quantity the number of units
     * @return a new amount equal to this times the quantity
     */
    public Money multiply(Quantity quantity) {
        return new Money(amount.multiply(BigDecimal.valueOf(quantity.value())));
    }

    /**
     * Tells whether this amount is strictly greater than another one.
     *
     * @param other the amount to compare with
     * @return true if this amount is greater than {@code other}
     */
    public boolean isGreaterThan(Money other) {
        return compareTo(other) > 0;
    }

    /**
     * Compares two amounts by value, ignoring their scale.
     *
     * @param other the amount to compare with
     * @return a negative number, zero or a positive number as this amount is less than,
     *     equal to or greater than {@code other}
     */
    @Override
    public int compareTo(Money other) {
        return amount.compareTo(other.amount);
    }

    private static BigDecimal withTwoDecimals(BigDecimal value) {
        try {
            return value.setScale(SCALE, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException(
                    "Amount must have at most two decimal places: " + value, e);
        }
    }
}
