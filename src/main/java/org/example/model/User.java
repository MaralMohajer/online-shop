package org.example.model;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * A registered account. Customers and admins are both users with a different role.
 *
 * <p>Only a hash of the password is stored, and it is never exposed through a getter.
 */
public class User {

    private final String id;
    private Email email;
    private PhoneNumber phone;
    private String passwordHash;
    private final UserRole role;
    private final LocalDateTime createdAt;
    private final Map<String, Address> addresses;
    private String defaultAddressId;

    /**
     * Creates a user with at least one way to contact them.
     *
     * @param email        the email address, or null
     * @param phone        the mobile number, or null
     * @param passwordHash the hash of the user's password
     * @param role         the user's role
     * @throws IllegalArgumentException if both email and phone are missing, or the hash or
     *     role is missing
     */
    public User(Email email, PhoneNumber phone, String passwordHash, UserRole role) {
        requireContact(email, phone);
        requirePasswordHash(passwordHash);
        if (role == null) {
            throw new IllegalArgumentException("User role must not be empty.");
        }
        this.id = UUID.randomUUID().toString();
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
        this.role = role;
        this.createdAt = LocalDateTime.now();
        this.addresses = new HashMap<>();
    }

    /**
     * Tells whether a password hash matches this user's password.
     *
     * @param candidateHash the hash of the password being checked
     * @return true if the hashes are equal
     */
    public boolean matchesPasswordHash(String candidateHash) {
        return passwordHash.equals(candidateHash);
    }

    /**
     * Replaces the stored password hash.
     *
     * @param newHash the hash of the new password
     * @throws IllegalArgumentException if the hash is empty
     */
    public void changePasswordHash(String newHash) {
        requirePasswordHash(newHash);
        this.passwordHash = newHash;
    }

    /**
     * Replaces the user's email and mobile number.
     *
     * @param email the new email, or null
     * @param phone the new mobile number, or null
     * @throws IllegalArgumentException if both are missing
     */
    public void updateContactInfo(Email email, PhoneNumber phone) {
        requireContact(email, phone);
        this.email = email;
        this.phone = phone;
    }

    /**
     * Adds a new address to the user's address book.
     *
     * @param address the address to add
     * @return the id of the new address
     * @throws IllegalArgumentException if the address is missing
     */
    public String addAddress(Address address) {
        requireAddress(address);
        String addressId = UUID.randomUUID().toString();
        addresses.put(addressId, address);
        return addressId;
    }

    /**
     * Replaces one of the user's addresses.
     *
     * @param addressId  the id of the address to replace
     * @param newAddress the new address
     * @throws IllegalArgumentException if the address id is unknown or the address is missing
     */
    public void updateAddress(String addressId, Address newAddress) {
        requireExistingAddress(addressId);
        requireAddress(newAddress);
        addresses.put(addressId, newAddress);
    }

    /**
     * Removes one of the user's addresses. Removing the default address clears the default.
     *
     * @param addressId the id of the address to remove
     * @throws IllegalArgumentException if the address id is unknown
     */
    public void removeAddress(String addressId) {
        requireExistingAddress(addressId);
        addresses.remove(addressId);
        if (addressId.equals(defaultAddressId)) {
            defaultAddressId = null;
        }
    }

    /**
     * Marks one of the user's addresses as the default.
     *
     * @param addressId the id of the address
     * @throws IllegalArgumentException if the address id is unknown
     */
    public void markAddressAsDefault(String addressId) {
        requireExistingAddress(addressId);
        this.defaultAddressId = addressId;
    }

    /**
     * Returns one of the user's addresses.
     *
     * @param addressId the id of the address
     * @return the address
     * @throws IllegalArgumentException if the user has no address with this id
     */
    public Address getAddress(String addressId) {
        requireExistingAddress(addressId);
        return addresses.get(addressId);
    }

    /**
     * Returns all addresses of the user.
     *
     * @return an unmodifiable copy mapping address id to address
     */
    public Map<String, Address> getAddresses() {
        return Map.copyOf(addresses);
    }

    /**
     * Returns the id of the default address, if one is set.
     *
     * @return the default address id, or empty
     */
    public Optional<String> getDefaultAddressId() {
        return Optional.ofNullable(defaultAddressId);
    }

    /**
     * Tells whether this user is an admin.
     *
     * @return true for admins
     */
    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    /**
     * Returns the user's id.
     *
     * @return the id
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the user's email, if any.
     *
     * @return the email, or empty
     */
    public Optional<Email> getEmail() {
        return Optional.ofNullable(email);
    }

    /**
     * Returns the user's mobile number, if any.
     *
     * @return the mobile number, or empty
     */
    public Optional<PhoneNumber> getPhone() {
        return Optional.ofNullable(phone);
    }

    /**
     * Returns the user's role.
     *
     * @return the role
     */
    public UserRole getRole() {
        return role;
    }

    /**
     * Returns when the account was created.
     *
     * @return the creation time
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    private static void requireContact(Email email, PhoneNumber phone) {
        if (email == null && phone == null) {
            throw new IllegalArgumentException(
                    "At least one of email or phone number is required.");
        }
    }

    private static void requirePasswordHash(String hash) {
        if (hash == null || hash.isBlank()) {
            throw new IllegalArgumentException("Password hash must not be empty.");
        }
    }

    private static void requireAddress(Address address) {
        if (address == null) {
            throw new IllegalArgumentException("Address must not be empty.");
        }
    }

    private void requireExistingAddress(String addressId) {
        if (addressId == null || !addresses.containsKey(addressId)) {
            throw new IllegalArgumentException("Address not found.");
        }
    }
}
