package org.example.service;

import org.example.model.Money;
import org.example.model.PaymentResult;

/**
 * An external payment gateway that charges a customer for an order.
 */
public interface PaymentGateway {

    /**
     * Charges an amount for an order.
     *
     * @param orderId the order being paid
     * @param amount  the amount to charge
     * @return the gateway's answer
     */
    PaymentResult charge(String orderId, Money amount);
}
