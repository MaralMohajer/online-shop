package org.example.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * A customer's order: an immutable snapshot of the cart plus its payment history.
 *
 * <p>The order starts in {@link OrderStatus#PENDING_PAYMENT}. Failed payments are recorded
 * but leave the status unchanged so the customer can pay again. Only a successful payment of
 * exactly the order total marks the order as {@link OrderStatus#PAID}.
 */
public class Order {

    private final String id;
    private final String customerId;
    private final List<OrderItem> items;
    private final LocalDateTime createdAt;
    private OrderStatus status;
    private Address shippingAddress;
    private final List<Payment> payments;

    private Order(String customerId, List<OrderItem> items) {
        this.id = UUID.randomUUID().toString();
        this.customerId = customerId;
        this.items = List.copyOf(items);
        this.createdAt = LocalDateTime.now();
        this.status = OrderStatus.PENDING_PAYMENT;
        this.payments = new ArrayList<>();
    }

    /**
     * Creates an order from the current content of a cart.
     *
     * @param cart the customer's cart
     * @return a new order waiting for payment
     * @throws IllegalStateException if the cart is empty, or a product can no longer be bought
     *     or does not have enough stock
     */
    public static Order fromCart(Cart cart) {
        if (cart.isEmpty()) {
            throw new IllegalStateException("Cannot create an order from an empty cart.");
        }
        cart.getItems().forEach(Order::requireAvailable);
        List<OrderItem> items = cart.getItems().stream()
                .map(OrderItem::from)
                .toList();
        return new Order(cart.getOwnerId(), items);
    }

    /**
     * Sets or changes the shipping address while the order is waiting for payment.
     *
     * @param address the shipping address
     * @throws IllegalArgumentException if the address is missing
     * @throws IllegalStateException    if the order is already paid
     */
    public void chooseShippingAddress(Address address) {
        if (address == null) {
            throw new IllegalArgumentException("Shipping address must not be empty.");
        }
        if (status != OrderStatus.PENDING_PAYMENT) {
            throw new IllegalStateException(
                    "The shipping address of a paid order cannot be changed.");
        }
        this.shippingAddress = address;
    }

    /**
     * Computes the order total from its items.
     *
     * @return the total amount to pay
     */
    public Money totalAmount() {
        return items.stream()
                .map(OrderItem::lineTotal)
                .reduce(Money.ZERO, Money::add);
    }

    /**
     * Tells whether the order can be paid now: it is waiting for payment and has a shipping
     * address.
     *
     * @return true if a payment can be made
     */
    public boolean canBePaid() {
        return status == OrderStatus.PENDING_PAYMENT && shippingAddress != null;
    }

    /**
     * Records a payment attempt. A successful payment of exactly the total marks the order as
     * paid; any other payment is only recorded.
     *
     * @param payment the payment attempt
     * @throws IllegalArgumentException if the payment is missing or belongs to another order
     * @throws IllegalStateException    if the order cannot be paid
     */
    public void recordPayment(Payment payment) {
        if (payment == null || !id.equals(payment.getOrderId())) {
            throw new IllegalArgumentException("Payment does not belong to this order.");
        }
        requirePayable();
        payments.add(payment);
        if (payment.isSuccessful() && payment.getAmount().compareTo(totalAmount()) == 0) {
            status = OrderStatus.PAID;
        }
    }

    /**
     * Tells whether the order has been paid.
     *
     * @return true if paid
     */
    public boolean isPaid() {
        return status == OrderStatus.PAID;
    }

    /**
     * Tells whether the order belongs to a customer.
     *
     * @param customerId the customer id
     * @return true if the order was placed by that customer
     */
    public boolean belongsTo(String customerId) {
        return this.customerId.equals(customerId);
    }

    /**
     * Tells whether the order contains a product.
     *
     * @param productId the product id
     * @return true if one of the items is that product
     */
    public boolean containsProduct(String productId) {
        return items.stream().anyMatch(item -> item.productId().equals(productId));
    }

    /**
     * Returns the order id.
     *
     * @return the id
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the id of the customer who placed the order.
     *
     * @return the customer id
     */
    public String getCustomerId() {
        return customerId;
    }

    /**
     * Returns the ordered items.
     *
     * @return an unmodifiable list of items
     */
    public List<OrderItem> getItems() {
        return items;
    }

    /**
     * Returns the order status.
     *
     * @return the status
     */
    public OrderStatus getStatus() {
        return status;
    }

    /**
     * Returns the shipping address, if one has been chosen.
     *
     * @return the address, or empty
     */
    public Optional<Address> getShippingAddress() {
        return Optional.ofNullable(shippingAddress);
    }

    /**
     * Returns every payment attempt for this order.
     *
     * @return an unmodifiable copy of the payments
     */
    public List<Payment> getPayments() {
        return List.copyOf(payments);
    }

    /**
     * Returns when the order was created.
     *
     * @return the creation time
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    private void requirePayable() {
        if (isPaid()) {
            throw new IllegalStateException("This order is already paid.");
        }
        if (shippingAddress == null) {
            throw new IllegalStateException("Choose a shipping address before paying.");
        }
    }

    private static void requireAvailable(CartItem item) {
        Product product = item.product();
        if (!product.isPurchasable()) {
            throw new IllegalStateException(
                    "Product " + product.getName() + " is no longer available.");
        }
        if (!product.hasStockFor(item.quantity())) {
            throw new IllegalStateException("Only " + product.getStock() + " units of "
                    + product.getName() + " are in stock.");
        }
    }
}
