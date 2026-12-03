package org.example.service;

import java.util.Random;
import java.util.UUID;

import org.example.model.Money;
import org.example.model.PaymentResult;

/**
 * A fake gateway that approves a charge with a fixed probability, so that both successful
 * and failed payments can be seen when running the shop.
 */
public class SimulatedPaymentGateway implements PaymentGateway {

    private static final double MIN_RATE = 0.0;
    private static final double MAX_RATE = 1.0;
    private static final String TRANSACTION_PREFIX = "TX-";

    private final Random random;
    private final double successRate;

    /**
     * Creates the gateway.
     *
     * @param random      the source of randomness
     * @param successRate the probability, from 0 to 1, that a charge succeeds
     * @throws IllegalArgumentException if the random source is missing or the rate is out of
     *     range
     */
    public SimulatedPaymentGateway(Random random, double successRate) {
        if (random == null) {
            throw new IllegalArgumentException("Random source must not be empty.");
        }
        if (successRate < MIN_RATE || successRate > MAX_RATE) {
            throw new IllegalArgumentException(
                    "Success rate must be between 0 and 1, but was " + successRate);
        }
        this.random = random;
        this.successRate = successRate;
    }

    /**
     * Simulates a charge. A failed charge reports that nothing was paid.
     *
     * @param orderId the order being paid
     * @param amount  the amount to charge
     * @return the simulated gateway answer
     */
    @Override
    public PaymentResult charge(String orderId, Money amount) {
        String transactionRef = TRANSACTION_PREFIX + UUID.randomUUID();
        if (random.nextDouble() < successRate) {
            return new PaymentResult(true, amount, transactionRef);
        }
        return new PaymentResult(false, Money.ZERO, transactionRef);
    }
}
