package org.example.model;

/**
 * The answer a payment gateway sends back for one charge.
 *
 * @param successful     whether the gateway approved the charge
 * @param paidAmount     the amount the gateway actually charged
 * @param transactionRef the gateway's reference for this transaction
 */
public record PaymentResult(boolean successful, Money paidAmount, String transactionRef) {

    /**
     * Validates that the gateway answer is complete.
     *
     * @throws IllegalArgumentException if the paid amount or reference is missing
     */
    public PaymentResult {
        if (paidAmount == null || transactionRef == null) {
            throw new IllegalArgumentException(
                    "Payment result needs a paid amount and a transaction reference.");
        }
    }
}
