package org.example.service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.example.model.Address;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.OrderStatus;
import org.example.model.Payment;
import org.example.model.Product;
import org.example.model.User;

/**
 * Runs the checkout and payment use cases and keeps all orders.
 *
 * <p>A customer can only reach their own orders; someone else's order is reported as not
 * found.
 */
public class OrderService {

    private final CartService cartService;
    private final ProductService productService;
    private final UserService userService;
    private final PaymentService paymentService;
    private final Map<String, Order> orders;

    /**
     * Creates the service.
     *
     * @param cartService    provides and clears customers' carts
     * @param productService finds the ordered products
     * @param userService    provides customers' addresses
     * @param paymentService charges orders
     */
    public OrderService(CartService cartService, ProductService productService,
                        UserService userService, PaymentService paymentService) {
        this.cartService = cartService;
        this.productService = productService;
        this.userService = userService;
        this.paymentService = paymentService;
        this.orders = new LinkedHashMap<>();
    }

    /**
     * Creates an order from the customer's cart and then empties the cart.
     *
     * @param customerId the customer id
     * @return the new order, waiting for payment
     * @throws IllegalStateException if the cart is empty or a product is no longer available
     */
    public Order checkout(String customerId) {
        Order order = Order.fromCart(cartService.getCart(customerId));
        orders.put(order.getId(), order);
        cartService.clearCart(customerId);
        return order;
    }

    /**
     * Sets the shipping address of an order to one of the customer's own addresses.
     *
     * @param customerId the customer id
     * @param orderId    the order id
     * @param addressId  the id of one of the customer's addresses
     * @throws IllegalArgumentException if the order or address is not found
     * @throws IllegalStateException    if the order is already paid
     */
    public void chooseShippingAddress(String customerId, String orderId, String addressId) {
        Order order = getCustomerOrder(customerId, orderId);
        Address address = userService.getById(customerId).getAddress(addressId);
        order.chooseShippingAddress(address);
    }

    /**
     * Returns one of the customer's orders.
     *
     * @param customerId the customer id
     * @param orderId    the order id
     * @return the order
     * @throws IllegalArgumentException if the order does not exist or belongs to someone else
     */
    public Order getCustomerOrder(String customerId, String orderId) {
        Order order = orders.get(orderId);
        if (order == null || !order.belongsTo(customerId)) {
            throw new IllegalArgumentException("Order not found.");
        }
        return order;
    }

    /**
     * Returns the customer's orders, newest first.
     *
     * @param customerId the customer id
     * @return an unmodifiable list of the customer's orders
     */
    public List<Order> listCustomerOrders(String customerId) {
        return orders.values().stream()
                .filter(order -> order.belongsTo(customerId))
                .sorted(newestFirst())
                .toList();
    }

    /**
     * Pays one of the customer's orders.
     *
     * <p>Stock is checked again before charging. On success the sold units are removed from
     * stock; on failure the order stays waiting for payment so it can be paid again.
     *
     * @param customerId the customer id
     * @param orderId    the order id
     * @return the payment record, successful or failed
     * @throws IllegalArgumentException if the order is not found
     * @throws IllegalStateException    if the order cannot be paid or stock is too low
     */
    public Payment payOrder(String customerId, String orderId) {
        Order order = getCustomerOrder(customerId, orderId);
        requirePayable(order);
        order.getItems().forEach(this::requireStillAvailable);
        Payment payment = paymentService.pay(order);
        order.recordPayment(payment);
        if (payment.isSuccessful()) {
            order.getItems().forEach(this::sellItem);
        }
        return payment;
    }

    /**
     * Returns every order in the shop, newest first, optionally filtered by status.
     *
     * @param admin  the acting user, who must be an admin
     * @param status the status to keep, or null for all orders
     * @return an unmodifiable list of orders
     * @throws IllegalStateException if the user is not an admin
     */
    public List<Order> listAllOrders(User admin, OrderStatus status) {
        if (admin == null || !admin.isAdmin()) {
            throw new IllegalStateException("Only admins can view all orders.");
        }
        return orders.values().stream()
                .filter(order -> status == null || order.getStatus() == status)
                .sorted(newestFirst())
                .toList();
    }

    /**
     * Tells whether a customer has a paid order containing a product.
     *
     * @param customerId the customer id
     * @param productId  the product id
     * @return true if the customer bought the product
     */
    public boolean hasPurchased(String customerId, String productId) {
        return orders.values().stream()
                .anyMatch(order -> order.belongsTo(customerId) && order.isPaid()
                        && order.containsProduct(productId));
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

    private static Comparator<Order> newestFirst() {
        return Comparator.comparing(Order::getCreatedAt).reversed();
    }
}
