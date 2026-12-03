package org.example;

import java.util.List;
import java.util.Random;
import java.util.Scanner;

import org.example.cli.AccountCli;
import org.example.cli.AdminCli;
import org.example.cli.AuthCli;
import org.example.cli.CartCli;
import org.example.cli.ConsoleNotificationSender;
import org.example.cli.InputReader;
import org.example.cli.MainMenuCli;
import org.example.cli.OrderCli;
import org.example.cli.ProductCli;
import org.example.cli.ReviewCli;
import org.example.model.Address;
import org.example.model.Category;
import org.example.model.Email;
import org.example.model.Money;
import org.example.model.PhoneNumber;
import org.example.model.ProductDetails;
import org.example.model.User;
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.CategoryService;
import org.example.service.NotificationSender;
import org.example.service.OrderService;
import org.example.service.PasswordHasher;
import org.example.service.PaymentService;
import org.example.service.ProductService;
import org.example.service.ReviewService;
import org.example.service.SimulatedPaymentGateway;
import org.example.service.UserService;

/**
 * Entry point: wires the layers together, adds the initial data and starts the menu.
 */
public class Main {

    private static final double PAYMENT_SUCCESS_RATE = 0.8;
    private static final String ADMIN_EMAIL = "admin@shop.com";
    private static final String ADMIN_PASSWORD = "admin1234";
    private static final String CUSTOMER_EMAIL = "customer@shop.com";
    private static final String CUSTOMER_PHONE = "09120000000";
    private static final String CUSTOMER_PASSWORD = "customer123";

    /**
     * Starts the online shop.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        PasswordHasher passwordHasher = new PasswordHasher();
        SimulatedPaymentGateway paymentGateway =
                new SimulatedPaymentGateway(new Random(), PAYMENT_SUCCESS_RATE);
        NotificationSender notificationSender = new ConsoleNotificationSender();

        UserService userService = new UserService(passwordHasher);
        AuthService authService =
                new AuthService(userService, passwordHasher, notificationSender);
        CategoryService categoryService = new CategoryService();
        ProductService productService = new ProductService(categoryService);
        CartService cartService = new CartService(productService);
        PaymentService paymentService = new PaymentService(paymentGateway);
        OrderService orderService =
                new OrderService(cartService, productService, userService, paymentService);
        ReviewService reviewService = new ReviewService(productService, orderService);

        User admin = userService.registerAdmin(new Email(ADMIN_EMAIL), ADMIN_PASSWORD);
        seedCustomer(userService);
        seedCatalogue(categoryService, productService, admin);

        InputReader inputReader = new InputReader(new Scanner(System.in));
        AuthCli authCli = new AuthCli(authService, userService, inputReader);
        AccountCli accountCli = new AccountCli(authService, userService, inputReader);
        ProductCli productCli =
                new ProductCli(productService, categoryService, reviewService, inputReader);
        CartCli cartCli = new CartCli(authService, cartService, inputReader);
        OrderCli orderCli =
                new OrderCli(authService, orderService, userService, accountCli, inputReader);
        ReviewCli reviewCli = new ReviewCli(authService, reviewService, inputReader);
        AdminCli adminCli = new AdminCli(authService, productService, categoryService,
                orderService, inputReader);
        MainMenuCli mainMenuCli = new MainMenuCli(authService, inputReader, authCli,
                accountCli, productCli, cartCli, orderCli, reviewCli, adminCli);

        mainMenuCli.start();
    }

    private static void seedCustomer(UserService userService) {
        PhoneNumber phone = new PhoneNumber(CUSTOMER_PHONE);
        User customer =
                userService.registerCustomer(new Email(CUSTOMER_EMAIL), phone, CUSTOMER_PASSWORD);
        Address home = new Address("Sara Ahmadi", phone, "Iran", "Tehran",
                "No. 12, Valiasr Street", "1234567890", "Home");
        String addressId = userService.addAddress(customer.getId(), home);
        userService.markAddressAsDefault(customer.getId(), addressId);
    }

    private static void seedCatalogue(CategoryService categoryService,
                                      ProductService productService, User admin) {
        Category laptops = categoryService.createCategory("Laptops");
        Category phones = categoryService.createCategory("Phones");
        Category books = categoryService.createCategory("Books");
        // Left empty on purpose so that a category without products can be shown.
        categoryService.createCategory("Accessories");

        productService.createProduct(admin, new ProductDetails("ThinkPad X1 Carbon",
                "Light business laptop with a 14-inch screen", "Lenovo", Money.of("1500.00"),
                laptops, List.of("https://example.com/images/thinkpad.jpg")), 5);
        productService.createProduct(admin, new ProductDetails("MacBook Air M3",
                "Thin and quiet laptop for everyday work", "Apple", Money.of("1300.00"),
                laptops, List.of("https://example.com/images/macbook-air.jpg")), 3);
        productService.createProduct(admin, new ProductDetails("Galaxy S24",
                "Android phone with a 6.2-inch display", "Samsung", Money.of("900.00"),
                phones, List.of()), 10);
        productService.createProduct(admin, new ProductDetails("iPhone 15",
                "Apple phone with USB-C", "Apple", Money.of("1000.00"),
                phones, List.of()), 0);
        productService.createProduct(admin, new ProductDetails("Clean Code",
                "A handbook of agile software craftsmanship", "Prentice Hall",
                Money.of("35.50"), books, List.of()), 20);
        productService.createProduct(admin, new ProductDetails("Effective Java",
                "Best practices for the Java platform", "Addison-Wesley",
                Money.of("45.00"), books, List.of()), 15);
    }
}
