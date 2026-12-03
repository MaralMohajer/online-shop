package org.example.model;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * A valid email address, stored in lower case so that comparisons ignore case.
 *
 * @param value the address in the form {@code name@domain.tld}
 */
public record Email(String value) {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    /**
     * Validates the format and normalizes the address to lower case.
     *
     * @throws IllegalArgumentException if the value is empty or not a valid email address
     */
    public Email {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Email must not be empty.");
        }
        value = value.trim().toLowerCase(Locale.ROOT);
        if (!EMAIL_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException(
                    "Email must look like name@domain.tld, but was: " + value);
        }
    }
}
