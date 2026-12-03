package org.example.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

import org.example.model.User;

/**
 * Handles login, logout, access checks and password recovery.
 *
 * <p>A wrong password and an unknown account produce the same message so that the shop does
 * not reveal which accounts exist.
 */
public class AuthService {

    private static final String INVALID_LOGIN_MESSAGE = "Invalid email/phone or password.";
    private static final int RESET_CODE_BOUND = 1_000_000;
    private static final String RESET_CODE_FORMAT = "%06d";

    private final UserService userService;
    private final PasswordHasher passwordHasher;
    private final NotificationSender notificationSender;
    private User currentUser;
    private final Map<String, String> resetCodes;

    /**
     * Creates the service.
     *
     * @param userService        finds and updates users
     * @param passwordHasher     hashes passwords for comparison
     * @param notificationSender delivers password reset codes
     */
    public AuthService(UserService userService, PasswordHasher passwordHasher,
                       NotificationSender notificationSender) {
        this.userService = userService;
        this.passwordHasher = passwordHasher;
        this.notificationSender = notificationSender;
        this.resetCodes = new HashMap<>();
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

    /**
     * Creates a six-digit reset code and sends it to the given contact.
     *
     * @param contact the registered email or mobile number
     * @throws IllegalArgumentException if no account has this contact
     */
    public void requestPasswordReset(String contact) {
        User user = findRegisteredUser(contact);
        String code = String.format(RESET_CODE_FORMAT,
                ThreadLocalRandom.current().nextInt(RESET_CODE_BOUND));
        resetCodes.put(user.getId(), code);
        notificationSender.send(contact.trim(), "Your password reset code is " + code);
    }

    /**
     * Sets a new password if the reset code is correct. Each code works only once.
     *
     * @param contact        the registered email or mobile number
     * @param code           the reset code the user received
     * @param newRawPassword the new password as typed
     * @throws IllegalArgumentException if the account is unknown, the code is wrong or used,
     *     or the new password is too short
     */
    public void resetPassword(String contact, String code, String newRawPassword) {
        User user = findRegisteredUser(contact);
        String expectedCode = resetCodes.get(user.getId());
        if (expectedCode == null || code == null || !expectedCode.equals(code.trim())) {
            throw new IllegalArgumentException(
                    "Reset code is invalid or has already been used.");
        }
        userService.resetPassword(user.getId(), newRawPassword);
        resetCodes.remove(user.getId());
    }

    private User findRegisteredUser(String contact) {
        return userService.findByContact(contact)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No account found for this email or phone number."));
    }
}
