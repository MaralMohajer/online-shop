package org.example.model;

import java.util.regex.Pattern;

/**
 * A shipping address saved by a customer.
 *
 * @param receiverName  the person who receives the parcel
 * @param phone         the receiver's mobile number
 * @param country       the country
 * @param city          the city
 * @param streetAddress the street, building and unit
 * @param postalCode    the ten-digit postal code
 * @param title         a short label such as "Home" or "Work"
 */
public record Address(String receiverName, PhoneNumber phone, String country, String city,
                      String streetAddress, String postalCode, String title) {

    private static final int POSTAL_CODE_LENGTH = 10;
    private static final Pattern POSTAL_CODE_PATTERN =
            Pattern.compile("\\d{" + POSTAL_CODE_LENGTH + "}");

    /**
     * Validates that no field is empty and that the postal code has ten digits.
     *
     * @throws IllegalArgumentException if a field is empty or the postal code is invalid
     */
    public Address {
        receiverName = requireText(receiverName, "Receiver name");
        country = requireText(country, "Country");
        city = requireText(city, "City");
        streetAddress = requireText(streetAddress, "Street address");
        postalCode = requireText(postalCode, "Postal code");
        title = requireText(title, "Address title");
        if (phone == null) {
            throw new IllegalArgumentException("Receiver phone number must not be empty.");
        }
        if (!POSTAL_CODE_PATTERN.matcher(postalCode).matches()) {
            throw new IllegalArgumentException("Postal code must be exactly "
                    + POSTAL_CODE_LENGTH + " digits, but was: " + postalCode);
        }
    }

    /**
     * Returns the address as one readable line.
     *
     * @return the formatted address
     */
    public String formatted() {
        return title + ": " + receiverName + ", " + streetAddress + ", " + city + ", " + country
                + ", postal code " + postalCode + ", phone " + phone.value();
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be empty.");
        }
        return value.trim();
    }
}
