package org.example.service;

import org.example.model.Money;
import org.example.model.Order;
import org.example.model.Payment;
import org.example.model.PaymentResult;
import org.example.model.PaymentStatus;

/**
 * Talks to the payment gateway and turns its answer into a payment record.
 */
public class PaymentService {

    private final PaymentGateway paymentGateway;

    /**
     * Creates the service.
     *
     * @param paymentGateway the gateway that charges customers
     */
    public PaymentService(PaymentGateway paymentGateway) {
        this.paymentGateway = paymentGateway;
    }

    /**
     * Charges the order total and checks the gateway's answer.
     *
     * <p>The amount always comes from the order, so the customer cannot change it. The
     * payment counts as successful only if the gateway approved it and charged exactly the
     * order total.
     *
     * @param order the order to pay
     * @return the payment record, successful or failed
     */
    public Payment pay(Order order) {
        Money total = order.totalAmount();
        PaymentResult result = paymentGateway.charge(order.getId(), total);
        boolean confirmed = result.successful() && result.paidAmount().compareTo(total) == 0;
        PaymentStatus status = confirmed ? PaymentStatus.SUCCESSFUL : PaymentStatus.FAILED;
        return new Payment(order.getId(), result.paidAmount(), status, result.transactionRef());
    }
}
