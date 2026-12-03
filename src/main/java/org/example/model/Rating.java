package org.example.model;

/**
 * A product score given by a customer, from {@link #MIN} to {@link #MAX}.
 *
 * @param value the score
 */
public record Rating(int value) {

    /** The lowest allowed score. */
    public static final int MIN = 1;
    /** The highest allowed score. */
    public static final int MAX = 5;

    /**
     * Validates that the score is within the allowed range.
     *
     * @throws IllegalArgumentException if the value is outside {@link #MIN}..{@link #MAX}
     */
    public Rating {
        if (value < MIN || value > MAX) {
            throw new IllegalArgumentException(
                    "Rating must be between " + MIN + " and " + MAX + ", but was " + value);
        }
    }
}
