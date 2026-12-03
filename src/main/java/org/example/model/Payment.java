package org.example.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * One payment attempt for an order. It never changes after creation because it is part of
 * the financial history.
 */
public class Payment {

    private final String id;
    private final String orderId;
    private final Money amount;
    private final PaymentStatus status;
    private final String transactionRef;
    private final LocalDateTime paidAt;

    /**
     * Records a payment attempt.
     *
     * @param orderId        the order being paid
     * @param amount         the amount the gateway charged
     * @param status         whether the attempt succeeded
     * @param transactionRef the gateway's transaction reference
     * @throws IllegalArgumentException if a field is missing
     */
    public Payment(String orderId, Money amount, PaymentStatus status, String transactionRef) {
        if (orderId == null || amount == null || status == null || transactionRef == null) {
            throw new IllegalArgumentException("Payment must have all of its fields.");
        }
        this.id = UUID.randomUUID().toString();
        this.orderId = orderId;
        this.amount = amount;
        this.status = status;
        this.transactionRef = transactionRef;
        this.paidAt = LocalDateTime.now();
    }

    /**
     * Tells whether the gateway approved this payment.
     *
     * @return true if successful
     */
    public boolean isSuccessful() {
        return status == PaymentStatus.SUCCESSFUL;
    }

    /**
     * Returns the payment id.
     *
     * @return the id
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the id of the paid order.
     *
     * @return the order id
     */
    public String getOrderId() {
        return orderId;
    }

    /**
     * Returns the charged amount.
     *
     * @return the amount
     */
    public Money getAmount() {
        return amount;
    }

    /**
     * Returns the payment status.
     *
     * @return the status
     */
    public PaymentStatus getStatus() {
        return status;
    }

    /**
     * Returns the gateway's transaction reference.
     *
     * @return the reference
     */
    public String getTransactionRef() {
        return transactionRef;
    }

    /**
     * Returns when the payment was made.
     *
     * @return the payment time
     */
    public LocalDateTime getPaidAt() {
        return paidAt;
    }
}
