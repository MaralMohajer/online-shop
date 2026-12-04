package org.example.service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.example.model.Address;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.User;

/**
 * Creates and keeps orders, and lets customers and admins find them.
 *
 * <p>A customer can only reach their own orders; someone else's order is reported as not
 * found.
 */
public class OrderService {

    private final CartService cartService;
    private final UserService userService;
    private final Map<String, Order> orders;

    /**
     * Creates the service.
     *
     * @param cartService provides and clears customers' carts
     * @param userService provides customers' addresses
     */
    public OrderService(CartService cartService, UserService userService) {
        this.cartService = cartService;
        this.userService = userService;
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

    private static Comparator<Order> newestFirst() {
        return Comparator.comparing(Order::getCreatedAt).reversed();
    }
}
