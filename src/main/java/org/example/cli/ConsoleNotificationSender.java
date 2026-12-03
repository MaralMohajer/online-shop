package org.example.cli;

import org.example.service.NotificationSender;

/**
 * Simulates sending an email or SMS by printing it to the console.
 */
public class ConsoleNotificationSender implements NotificationSender {

    /**
     * Prints the message as if it had been sent.
     *
     * @param contact the email address or mobile number
     * @param message the message text
     */
    @Override
    public void send(String contact, String message) {
        System.out.println("[Simulated message to " + contact + "] " + message);
    }
}
