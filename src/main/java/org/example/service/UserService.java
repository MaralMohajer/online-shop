package org.example.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.example.model.Address;
import org.example.model.Email;
import org.example.model.PhoneNumber;
import org.example.model.User;
import org.example.model.UserRole;

/**
 * Registers users and manages their account data and addresses.
 *
 * <p>Email and phone uniqueness is checked here because only this service sees every user.
 */
public class UserService {

    /** The shortest allowed password; a design assumption, not given by the stories. */
    public static final int MIN_PASSWORD_LENGTH = 8;

    private static final String EMAIL_MARKER = "@";

    private final PasswordHasher passwordHasher;
    private final Map<String, User> users;

    /**
     * Creates the service.
     *
     * @param passwordHasher hashes passwords before they are stored
     */
    public UserService(PasswordHasher passwordHasher) {
        this.passwordHasher = passwordHasher;
        this.users = new HashMap<>();
    }

    /**
     * Registers a new customer.
     *
     * @param email       the email, or null
     * @param phone       the mobile number, or null
     * @param rawPassword the password as typed
     * @return the new customer
     * @throws IllegalArgumentException if both contacts are missing, a contact is already
     *     registered, or the password is too short
     */
    public User registerCustomer(Email email, PhoneNumber phone, String rawPassword) {
        return register(email, phone, rawPassword, UserRole.CUSTOMER);
    }

    /**
     * Registers an admin. Only used for the initial data.
     *
     * @param email       the admin's email
     * @param rawPassword the password as typed
     * @return the new admin
     * @throws IllegalArgumentException if the email is already registered or the password is
     *     too short
     */
    public User registerAdmin(Email email, String rawPassword) {
        return register(email, null, rawPassword, UserRole.ADMIN);
    }

    /**
     * Finds a user by email or mobile number.
     *
     * @param contact an email address or mobile number
     * @return the user, or empty if nobody has this contact
     */
    public Optional<User> findByContact(String contact) {
        if (contact == null || contact.isBlank()) {
            return Optional.empty();
        }
        String trimmed = contact.trim();
        return users.values().stream()
                .filter(user -> hasContact(user, trimmed))
                .findFirst();
    }

    /**
     * Returns a user by id.
     *
     * @param userId the user id
     * @return the user
     * @throws IllegalArgumentException if no user has this id
     */
    public User getById(String userId) {
        User user = users.get(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found.");
        }
        return user;
    }

    /**
     * Replaces a user's email and mobile number.
     *
     * @param userId the user id
     * @param email  the new email, or null
     * @param phone  the new mobile number, or null
     * @throws IllegalArgumentException if the user is unknown, both contacts are missing, or a
     *     contact belongs to another user
     */
    public void updateContactInfo(String userId, Email email, PhoneNumber phone) {
        User user = getById(userId);
        requireUniqueContact(email, phone, userId);
        user.updateContactInfo(email, phone);
    }

    /**
     * Sets a new password for a user.
     *
     * @param userId         the user id
     * @param newRawPassword the new password as typed
     * @throws IllegalArgumentException if the user is unknown or the password is too short
     */
    public void resetPassword(String userId, String newRawPassword) {
        User user = getById(userId);
        requireValidPassword(newRawPassword);
        user.changePasswordHash(passwordHasher.hash(newRawPassword));
    }

    /**
     * Adds an address to a user.
     *
     * @param userId  the user id
     * @param address the new address
     * @return the id of the new address
     * @throws IllegalArgumentException if the user is unknown or the address is missing
     */
    public String addAddress(String userId, Address address) {
        return getById(userId).addAddress(address);
    }

    /**
     * Replaces one of a user's addresses.
     *
     * @param userId    the user id
     * @param addressId the address id
     * @param address   the new address
     * @throws IllegalArgumentException if the user or address is unknown
     */
    public void updateAddress(String userId, String addressId, Address address) {
        getById(userId).updateAddress(addressId, address);
    }

    /**
     * Removes one of a user's addresses.
     *
     * @param userId    the user id
     * @param addressId the address id
     * @throws IllegalArgumentException if the user or address is unknown
     */
    public void removeAddress(String userId, String addressId) {
        getById(userId).removeAddress(addressId);
    }

    /**
     * Marks one of a user's addresses as the default.
     *
     * @param userId    the user id
     * @param addressId the address id
     * @throws IllegalArgumentException if the user or address is unknown
     */
    public void markAddressAsDefault(String userId, String addressId) {
        getById(userId).markAddressAsDefault(addressId);
    }

    private User register(Email email, PhoneNumber phone, String rawPassword, UserRole role) {
        requireUniqueContact(email, phone, null);
        requireValidPassword(rawPassword);
        User user = new User(email, phone, passwordHasher.hash(rawPassword), role);
        users.put(user.getId(), user);
        return user;
    }

    private void requireUniqueContact(Email email, PhoneNumber phone, String ownerId) {
        for (User other : users.values()) {
            if (other.getId().equals(ownerId)) {
                continue;
            }
            if (email != null && other.getEmail().filter(email::equals).isPresent()) {
                throw new IllegalArgumentException("Email is already registered: "
                        + email.value());
            }
            if (phone != null && other.getPhone().filter(phone::equals).isPresent()) {
                throw new IllegalArgumentException("Phone number is already registered: "
                        + phone.value());
            }
        }
    }

    private static void requireValidPassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Password must not be empty.");
        }
        if (rawPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
    }

    private static boolean hasContact(User user, String contact) {
        if (contact.contains(EMAIL_MARKER)) {
            return user.getEmail()
                    .map(email -> email.value().equalsIgnoreCase(contact))
                    .orElse(false);
        }
        return user.getPhone()
                .map(phone -> phone.value().equals(contact))
                .orElse(false);
    }
}
