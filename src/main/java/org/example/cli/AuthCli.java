package org.example.cli;

import java.util.Optional;

import org.example.model.Email;
import org.example.model.PhoneNumber;
import org.example.model.User;
import org.example.service.AuthService;
import org.example.service.PasswordResetService;
import org.example.service.UserService;

/**
 * Terminal screens for registration, login, logout and password recovery.
 */
public class AuthCli {

    private final AuthService authService;
    private final PasswordResetService passwordResetService;
    private final UserService userService;
    private final InputReader inputReader;

    /**
     * Creates the screens.
     *
     * @param authService handles login and logout
     * @param passwordResetService handles password recovery
     * @param userService registers customers
     * @param inputReader reads user input
     */
    public AuthCli(AuthService authService, PasswordResetService passwordResetService,
                   UserService userService,
                   InputReader inputReader) {
        this.authService = authService;
        this.passwordResetService = passwordResetService;
        this.userService = userService;
        this.inputReader = inputReader;
    }

    /**
     * Registers a new customer (DS01).
     */
    public void register() {
        System.out.println("-- Register --");
        Optional<String> email = inputReader.readOptional("Email (Enter to skip): ");
        Optional<String> phone =
                inputReader.readOptional("Mobile number 09xxxxxxxxx (Enter to skip): ");
        String password = inputReader.readLine("Password (at least "
                + UserService.MIN_PASSWORD_LENGTH + " characters): ");
        userService.registerCustomer(email.map(Email::new).orElse(null),
                phone.map(PhoneNumber::new).orElse(null), password);
        System.out.println("Your account was created. You can now log in.");
    }

    /**
     * Logs a user in (DS02, DS02b).
     */
    public void login() {
        System.out.println("-- Login --");
        String contact = inputReader.readLine("Email or mobile number: ");
        String password = inputReader.readLine("Password: ");
        User user = authService.login(contact, password);
        String greeting = user.isAdmin() ? "Welcome, admin." : "Welcome back!";
        System.out.println(greeting);
    }

    /**
     * Logs the current user out (DS03).
     */
    public void logout() {
        authService.requireLoggedIn();
        authService.logout();
        System.out.println("You have been logged out.");
    }

    /**
     * Sends a reset code and sets a new password (DS04).
     */
    public void resetPassword() {
        System.out.println("-- Reset password --");
        String contact = inputReader.readLine("Registered email or mobile number: ");
        passwordResetService.requestPasswordReset(contact);
        String code = inputReader.readLine("Reset code: ");
        String newPassword = inputReader.readLine("New password: ");
        passwordResetService.resetPassword(contact, code, newPassword);
        System.out.println("Your password was updated. You can now log in.");
    }
}
