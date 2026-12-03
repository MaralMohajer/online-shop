package org.example.service;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.example.model.Address;
import org.example.model.Category;
import org.example.model.Email;
import org.example.model.Money;
import org.example.model.Order;
import org.example.model.PaymentResult;
import org.example.model.PhoneNumber;
import org.example.model.Product;
import org.example.model.ProductDetails;
import org.example.model.Quantity;
import org.example.model.User;

/** Dependency-free regression checks for the core shop workflow. */
public final class ServiceRegressionTest {

    private ServiceRegressionTest() {
    }

    public static void main(String[] args) {
        PasswordHasher hasher = new PasswordHasher();
        UserService users = new UserService(hasher);
        User admin = users.registerAdmin(new Email("admin@example.com"), "admin1234");
        User customer = users.registerCustomer(new Email("buyer@example.com"),
                new PhoneNumber("09120000000"), "buyer1234");

        AuthService auth = new AuthService(users, hasher);
        check(auth.login("buyer@example.com", "buyer1234") == customer,
                "Customer should log in");
        auth.logout();
        expectFailure(() -> auth.login("buyer@example.com", "wrong-password"));

        AtomicReference<String> sentMessage = new AtomicReference<>();
        PasswordResetService resets = new PasswordResetService(users,
                (contact, message) -> sentMessage.set(message));
        resets.requestPasswordReset("buyer@example.com");
        String code = sentMessage.get().substring(sentMessage.get().length() - 6);
        expectFailure(() -> resets.resetPassword("buyer@example.com", "invalid", "changed123"));
        resets.resetPassword("buyer@example.com", code, "changed123");
        expectFailure(() -> resets.resetPassword("buyer@example.com", code, "another123"));
        check(auth.login("buyer@example.com", "changed123") == customer,
                "New password should work");

        CategoryService categories = new CategoryService();
        Category category = categories.createCategory("Books");
        ProductService products = new ProductService(categories);
        Product product = products.createProduct(admin, new ProductDetails("Book", "Test book",
                "Publisher", Money.of("20.00"), category, List.of()), 3);
        expectFailure(() -> products.createProduct(admin, new ProductDetails("Other", "",
                "Publisher", Money.of("20.00"), new Category("Not registered"), List.of()), 1));
        InventoryService inventory = new InventoryService(products);
        expectFailure(() -> inventory.changeStock(customer, product.getId(), 1));
        expectFailure(() -> inventory.changeStock(admin, product.getId(), Integer.MAX_VALUE));
        check(product.getStock() == 3, "Overflow must leave stock unchanged");

        String addressId = users.addAddress(customer.getId(), new Address("Buyer",
                new PhoneNumber("09120000000"), "Iran", "Tehran", "Street 1",
                "1234567890", "Home"));
        CartService carts = new CartService(products);
        carts.addToCart(customer.getId(), product.getId(), new Quantity(2));
        OrderService orders = new OrderService(carts, users);
        Order order = orders.checkout(customer.getId());
        check(carts.getCart(customer.getId()).isEmpty(), "Checkout should empty the cart");
        orders.chooseShippingAddress(customer.getId(), order.getId(), addressId);
        expectFailure(() -> orders.getCustomerOrder(admin.getId(), order.getId()));

        AtomicInteger attempts = new AtomicInteger();
        PaymentGateway gateway = (orderId, amount) -> attempts.getAndIncrement() == 0
                ? new PaymentResult(false, Money.ZERO, "failed")
                : new PaymentResult(true, amount, "paid");
        OrderPaymentService payments = new OrderPaymentService(orders, products,
                new PaymentService(gateway));
        check(!payments.payOrder(customer.getId(), order.getId()).isSuccessful(),
                "First payment should fail");
        check(!order.isPaid() && product.getStock() == 3,
                "Failed payment must preserve order and stock");
        check(payments.payOrder(customer.getId(), order.getId()).isSuccessful(),
                "Second payment should succeed");
        check(order.isPaid() && product.getStock() == 1,
                "Successful payment should update order and stock");
        expectFailure(() -> payments.payOrder(customer.getId(), order.getId()));
        System.out.println("Service regression checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void expectFailure(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected the action to fail");
        } catch (IllegalArgumentException | IllegalStateException expected) {
            // The rejected action is the behavior under test.
        }
    }
}
