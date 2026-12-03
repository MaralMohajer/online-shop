package org.example.service;

/**
 * Sends a message to a user by email or SMS.
 *
 * <p>The implementation lives in the CLI layer because the simulated sender prints to the
 * console.
 */
public interface NotificationSender {

    /**
     * Sends a message.
     *
     * @param contact the email address or mobile number to send to
     * @param message the message text
     */
    void send(String contact, String message);
}
