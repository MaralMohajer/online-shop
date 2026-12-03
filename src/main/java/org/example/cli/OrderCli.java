package org.example.cli;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.example.model.Address;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.OrderStatus;
import org.example.model.Payment;
import org.example.model.User;
import org.example.service.AuthService;
import org.example.service.OrderService;
import org.example.service.OrderPaymentService;
import org.example.service.UserService;

/**
 * Terminal screens for checkout, payment and the customer's order history.
 */
public class OrderCli {

    private final AuthService authService;
    private final OrderService orderService;
    private final OrderPaymentService orderPaymentService;
    private final UserService userService;
    private final AccountCli accountCli;
    private final InputReader inputReader;

    /**
     * Creates the screens.
     *
     * @param authService  provides the logged-in customer
     * @param orderService runs checkout and order queries
     * @param orderPaymentService pays existing orders
     * @param userService  provides the customer's addresses
     * @param accountCli   adds an address during checkout when the customer has none
     * @param inputReader  reads user input
     */
    public OrderCli(AuthService authService, OrderService orderService,
                    OrderPaymentService orderPaymentService,
                    UserService userService, AccountCli accountCli, InputReader inputReader) {
        this.authService = authService;
        this.orderService = orderService;
        this.orderPaymentService = orderPaymentService;
        this.userService = userService;
        this.accountCli = accountCli;
        this.inputReader = inputReader;
    }

    /**
     * Turns the cart into an order, then chooses the address, shows the final amount and
     * pays (DS20, DS21, DS22, DS23/DS24).
     */
    public void checkout() {
        String customerId = customerId();
        Order order = orderService.checkout(customerId);
        System.out.println("Your order was created and your cart was emptied.");
        chooseAddress(order);
        Order current = orderService.getCustomerOrder(customerId, order.getId());
        System.out.println("Final amount to pay: " + current.totalAmount().amount());
        pay(current);
    }

    /**
     * Pays an order that is still waiting for payment, for example after a failed attempt
     * (DS23, DS24).
     */
    public void payPendingOrder() {
        List<Order> pending = orderService.listCustomerOrders(customerId()).stream()
                .filter(order -> order.getStatus() == OrderStatus.PENDING_PAYMENT)
                .toList();
        if (pending.isEmpty()) {
            System.out.println("You have no orders waiting for payment.");
            return;
        }
        Order order = inputReader.readChoice("Choose an order to pay:", pending,
                OrderCli::summarize);
        if (order.getShippingAddress().isEmpty()) {
            chooseAddress(order);
        }
        System.out.println("Final amount to pay: " + order.totalAmount().amount());
        pay(order);
    }

    /**
     * Lists the customer's orders with their status, newest first (DS26).
     */
    public void listOrders() {
        List<Order> orders = orderService.listCustomerOrders(customerId());
        System.out.println("-- My orders --");
        if (orders.isEmpty()) {
            System.out.println("You have no orders yet.");
        }
        orders.forEach(order -> System.out.println("- " + summarize(order)));
    }

    /**
     * Shows the items, amount, address and status of one order (DS27).
     */
    public void showOrderDetails() {
        Order order = inputReader.readChoice("Choose an order:",
                orderService.listCustomerOrders(customerId()), OrderCli::summarize);
        System.out.println("-- Order from " + order.getCreatedAt().toLocalDate() + " --");
        for (OrderItem item : order.getItems()) {
            System.out.println("- " + item.productName() + " x " + item.quantity().value()
                    + " (unit price " + item.unitPrice().amount() + ") = "
                    + item.lineTotal().amount());
        }
        System.out.println("Total:   " + order.totalAmount().amount());
        System.out.println("Address: " + order.getShippingAddress().map(Address::formatted)
                .orElse("not chosen yet"));
        System.out.println("Status:  " + order.getStatus());
    }

    private void chooseAddress(Order order) {
        String customerId = customerId();
        if (userService.getById(customerId).getAddresses().isEmpty()) {
            System.out.println("You have no saved address yet. Please add one now.");
            accountCli.addAddress();
        }
        User customer = userService.getById(customerId);
        List<Map.Entry<String, Address>> addresses = customer.getAddresses().entrySet()
                .stream()
                .sorted(Comparator.comparing(entry -> entry.getValue().title()))
                .toList();
        Map.Entry<String, Address> chosen = inputReader.readChoice(
                "Choose the shipping address:", addresses,
                entry -> entry.getValue().formatted());
        orderService.chooseShippingAddress(customerId, order.getId(), chosen.getKey());
        System.out.println("The shipping address was set.");
    }

    private void pay(Order order) {
        Payment payment = orderPaymentService.payOrder(customerId(), order.getId());
        if (payment.isSuccessful()) {
            System.out.println("Payment successful (transaction " + payment.getTransactionRef()
                    + "). Your order is now paid.");
            return;
        }
        System.out.println("Payment failed. Your order is still waiting for payment; "
                + "you can try again with 'Pay a pending order'.");
    }

    private String customerId() {
        return authService.requireLoggedIn().getId();
    }

    private static String summarize(Order order) {
        return order.getCreatedAt().toLocalDate() + " | " + order.getItems().size()
                + " item(s) | total " + order.totalAmount().amount() + " | "
                + order.getStatus();
    }
}
