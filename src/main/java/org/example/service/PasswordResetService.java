package org.example.service;

import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;

import org.example.model.User;

/** Issues single-use password reset codes and updates account passwords. */
public class PasswordResetService {

    private static final int RESET_CODE_BOUND = 1_000_000;
    private static final String RESET_CODE_FORMAT = "%06d";

    private final UserService userService;
    private final NotificationSender notificationSender;
    private final SecureRandom random = new SecureRandom();
    private final Map<String, String> resetCodes = new HashMap<>();

    public PasswordResetService(UserService userService,
                                NotificationSender notificationSender) {
        this.userService = userService;
        this.notificationSender = notificationSender;
    }

    public void requestPasswordReset(String contact) {
        User user = findRegisteredUser(contact);
        String code = String.format(RESET_CODE_FORMAT, random.nextInt(RESET_CODE_BOUND));
        resetCodes.put(user.getId(), code);
        notificationSender.send(contact.trim(), "Your password reset code is " + code);
    }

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
