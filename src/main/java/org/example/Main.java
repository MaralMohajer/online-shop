package org.example;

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
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.CategoryService;
import org.example.service.InventoryService;
import org.example.service.NotificationSender;
import org.example.service.OrderService;
import org.example.service.OrderPaymentService;
import org.example.service.PasswordHasher;
import org.example.service.PasswordResetService;
import org.example.service.PaymentService;
import org.example.service.ProductService;
import org.example.service.ReviewService;
import org.example.service.SimulatedPaymentGateway;
import org.example.service.UserService;

/**
 * Entry point: wires the layers together and starts the menu.
 */
public class Main {

    private static final double PAYMENT_SUCCESS_RATE = 0.8;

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
        AuthService authService = new AuthService(userService, passwordHasher);
        PasswordResetService passwordResetService =
                new PasswordResetService(userService, notificationSender);
        CategoryService categoryService = new CategoryService();
        ProductService productService = new ProductService(categoryService);
        InventoryService inventoryService = new InventoryService(productService);
        CartService cartService = new CartService(productService);
        PaymentService paymentService = new PaymentService(paymentGateway);
        OrderService orderService = new OrderService(cartService, userService);
        OrderPaymentService orderPaymentService =
                new OrderPaymentService(orderService, productService, paymentService);
        ReviewService reviewService = new ReviewService(productService, orderService);

        DemoData.seed(userService, categoryService, productService);

        InputReader inputReader = new InputReader(new Scanner(System.in));
        AuthCli authCli = new AuthCli(authService, passwordResetService, userService,
                inputReader);
        AccountCli accountCli = new AccountCli(authService, userService, inputReader);
        ProductCli productCli =
                new ProductCli(productService, categoryService, reviewService, inputReader);
        CartCli cartCli = new CartCli(authService, cartService, inputReader);
        OrderCli orderCli =
                new OrderCli(authService, orderService, orderPaymentService, userService,
                        accountCli, inputReader);
        ReviewCli reviewCli = new ReviewCli(authService, reviewService, inputReader);
        AdminCli adminCli = new AdminCli(authService, productService, inventoryService,
                categoryService, orderService, inputReader);
        MainMenuCli mainMenuCli = new MainMenuCli(authService, inputReader, authCli,
                accountCli, productCli, cartCli, orderCli, reviewCli, adminCli);

        mainMenuCli.start();
    }
}
