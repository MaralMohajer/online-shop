package org.example.service;

import java.util.Optional;

import org.example.model.User;

/**
 * Handles login, logout and access checks.
 *
 * <p>A wrong password and an unknown account produce the same message so that the shop does
 * not reveal which accounts exist.
 */
public class AuthService {

    private static final String INVALID_LOGIN_MESSAGE = "Invalid email/phone or password.";

    private final UserService userService;
    private final PasswordHasher passwordHasher;
    private User currentUser;

    /**
     * Creates the service.
     *
     * @param userService        finds and updates users
     * @param passwordHasher     hashes passwords for comparison
     */
    public AuthService(UserService userService, PasswordHasher passwordHasher) {
        this.userService = userService;
        this.passwordHasher = passwordHasher;
    }

    /**
     * Logs a user in with an email or mobile number and a password.
     *
     * @param contact     the email or mobile number
     * @param rawPassword the password as typed
     * @return the logged-in user
     * @throws IllegalArgumentException if a field is empty or the credentials are wrong
     */
    public User login(String contact, String rawPassword) {
        if (contact == null || contact.isBlank() || rawPassword == null
                || rawPassword.isBlank()) {
            throw new IllegalArgumentException(
                    "Email/phone and password must not be empty.");
        }
        String candidateHash = passwordHasher.hash(rawPassword);
        User user = userService.findByContact(contact)
                .filter(found -> found.matchesPasswordHash(candidateHash))
                .orElseThrow(() -> new IllegalArgumentException(INVALID_LOGIN_MESSAGE));
        currentUser = user;
        return user;
    }

    /**
     * Logs the current user out.
     */
    public void logout() {
        currentUser = null;
    }

    /**
     * Returns the logged-in user, if any.
     *
     * @return the current user, or empty for a guest
     */
    public Optional<User> getCurrentUser() {
        return Optional.ofNullable(currentUser);
    }

    /**
     * Returns the logged-in user or fails.
     *
     * @return the current user
     * @throws IllegalStateException if nobody is logged in
     */
    public User requireLoggedIn() {
        return getCurrentUser()
                .orElseThrow(() -> new IllegalStateException("Please log in first."));
    }

    /**
     * Returns the logged-in admin or fails.
     *
     * @return the current user, who is an admin
     * @throws IllegalStateException if nobody is logged in or the user is not an admin
     */
    public User requireAdmin() {
        User user = requireLoggedIn();
        if (!user.isAdmin()) {
            throw new IllegalStateException("Only admins can do this.");
        }
        return user;
    }

}
