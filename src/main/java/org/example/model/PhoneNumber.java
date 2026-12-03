package org.example.model;

import java.util.regex.Pattern;

/**
 * An Iranian mobile number in the form {@code 09xxxxxxxxx}.
 *
 * @param value the eleven-digit number starting with {@code 09}
 */
public record PhoneNumber(String value) {

    private static final Pattern PHONE_PATTERN = Pattern.compile("09\\d{9}");

    /**
     * Validates the format of the number.
     *
     * @throws IllegalArgumentException if the value is empty or not in the form 09xxxxxxxxx
     */
    public PhoneNumber {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Phone number must not be empty.");
        }
        value = value.trim();
        if (!PHONE_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException(
                    "Phone number must be 09 followed by 9 digits, but was: " + value);
        }
    }
}
