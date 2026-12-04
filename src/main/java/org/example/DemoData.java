package org.example;

import java.util.List;

import org.example.model.Address;
import org.example.model.Category;
import org.example.model.Email;
import org.example.model.Money;
import org.example.model.PhoneNumber;
import org.example.model.ProductDetails;
import org.example.model.User;
import org.example.service.CategoryService;
import org.example.service.ProductService;
import org.example.service.UserService;

/** Supplies sample data for the terminal demo. */
final class DemoData {

    private static final String ADMIN_EMAIL = "admin@shop.com";
    private static final String ADMIN_PASSWORD = "admin1234";
    private static final String CUSTOMER_EMAIL = "customer@shop.com";
    private static final String CUSTOMER_PHONE = "09120000000";
    private static final String CUSTOMER_PASSWORD = "customer123";

    private DemoData() {
    }

    static void seed(UserService userService, CategoryService categoryService,
                     ProductService productService) {
        User admin = userService.registerAdmin(new Email(ADMIN_EMAIL), ADMIN_PASSWORD);
        seedCustomer(userService);
        seedCatalogue(categoryService, productService, admin);
    }

    private static void seedCustomer(UserService userService) {
        PhoneNumber phone = new PhoneNumber(CUSTOMER_PHONE);
        User customer = userService.registerCustomer(new Email(CUSTOMER_EMAIL), phone,
                CUSTOMER_PASSWORD);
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
