package org.example.service;

import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.Payment;
import org.example.model.Product;

/** Coordinates payment and stock changes for an existing order. */
public class OrderPaymentService {

    private final OrderService orderService;
    private final ProductService productService;
    private final PaymentService paymentService;

    public OrderPaymentService(OrderService orderService, ProductService productService,
                               PaymentService paymentService) {
        this.orderService = orderService;
        this.productService = productService;
        this.paymentService = paymentService;
    }

    /** A failed charge leaves the order payable and its stock unchanged. */
    public Payment payOrder(String customerId, String orderId) {
        Order order = orderService.getCustomerOrder(customerId, orderId);
        requirePayable(order);
        order.getItems().forEach(this::requireStillAvailable);
        Payment payment = paymentService.pay(order);
        order.recordPayment(payment);
        if (payment.isSuccessful()) {
            order.getItems().forEach(this::sellItem);
        }
        return payment;
    }

    private static void requirePayable(Order order) {
        if (order.isPaid()) {
            throw new IllegalStateException("This order is already paid.");
        }
        if (!order.canBePaid()) {
            throw new IllegalStateException("Choose a shipping address before paying.");
        }
    }

    private void requireStillAvailable(OrderItem item) {
        Product product = productService.getProduct(item.productId());
        if (!product.isPurchasable() || !product.hasStockFor(item.quantity())) {
            throw new IllegalStateException("Product " + item.productName()
                    + " is no longer available in the ordered quantity.");
        }
    }

    private void sellItem(OrderItem item) {
        productService.getProduct(item.productId()).sell(item.quantity());
    }
}
