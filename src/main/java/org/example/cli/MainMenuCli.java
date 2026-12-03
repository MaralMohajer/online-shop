package org.example.cli;

import java.util.NoSuchElementException;

import org.example.model.Product;
import org.example.model.User;
import org.example.service.AuthService;

/**
 * Builds the menus and shows the one that fits the logged-in user's role.
 *
 * <p>Guests and customers get a short main menu that leads to submenus. Browsing works on a
 * current product list that can be searched, filtered and sorted; a customer opens a product
 * from it to add it to the cart, review it or rate it.
 */
public class MainMenuCli {

    private static final String EXIT = "Exit";
    private static final String BACK = "Back";

    private final AuthService authService;
    private final InputReader inputReader;
    private final AuthCli authCli;
    private final AccountCli accountCli;
    private final ProductCli productCli;
    private final CartCli cartCli;
    private final OrderCli orderCli;
    private final ReviewCli reviewCli;
    private final AdminCli adminCli;

    /**
     * Creates the main menu.
     *
     * @param authService provides the logged-in user
     * @param inputReader reads user input
     * @param authCli     registration and login screens
     * @param accountCli  profile and address screens
     * @param productCli  catalogue screens
     * @param cartCli     cart screens
     * @param orderCli    checkout and order screens
     * @param reviewCli   review and rating screens
     * @param adminCli    admin screens
     */
    public MainMenuCli(AuthService authService, InputReader inputReader, AuthCli authCli,
                       AccountCli accountCli, ProductCli productCli, CartCli cartCli,
                       OrderCli orderCli, ReviewCli reviewCli, AdminCli adminCli) {
        this.authService = authService;
        this.inputReader = inputReader;
        this.authCli = authCli;
        this.accountCli = accountCli;
        this.productCli = productCli;
        this.cartCli = cartCli;
        this.orderCli = orderCli;
        this.reviewCli = reviewCli;
        this.adminCli = adminCli;
    }

    /**
     * Shows the menu for the current user until they choose to exit. After a login or
     * logout the menu for the new role is shown.
     */
    public void start() {
        try {
            boolean exitChosen = false;
            while (!exitChosen) {
                exitChosen = menuForCurrentUser().run();
            }
        } catch (NoSuchElementException e) {
            // The input stream was closed (for example, end of a piped script).
            System.out.println();
        }
        System.out.println("Goodbye!");
    }

    private Menu menuForCurrentUser() {
        User user = authService.getCurrentUser().orElse(null);
        if (user == null) {
            return guestMenu();
        }
        return user.isAdmin() ? adminMenu() : customerMenu();
    }

    private Menu guestMenu() {
        return new Menu(inputReader, "=== Online Shop (guest) ===", EXIT)
                .openWhile(() -> authService.getCurrentUser().isEmpty())
                .screen("Products", () -> openProducts(false))
                .action("Register", authCli::register)
                .action("Log in", authCli::login)
                .action("Reset password", authCli::resetPassword);
    }

    private Menu customerMenu() {
        return new Menu(inputReader, "=== Online Shop (customer) ===", EXIT)
                .openWhile(() -> authService.getCurrentUser().isPresent())
                .screen("Products", () -> openProducts(true))
                .screen("Cart", () -> cartMenu().run())
                .screen("Orders", () -> ordersMenu().run())
                .screen("Account", () -> accountMenu().run())
                .action("Log out", authCli::logout);
    }

    private Menu adminMenu() {
        return new Menu(inputReader, "=== Online Shop (admin) ===", EXIT)
                .openWhile(() -> authService.getCurrentUser().isPresent())
                .action("Show stock", adminCli::showStock)
                .action("Change stock", adminCli::changeStock)
                .action("Create product", adminCli::createProduct)
                .action("Edit product", adminCli::editProduct)
                .action("Deactivate product", adminCli::deactivateProduct)
                .action("Manage orders", adminCli::manageOrders)
                .action("Log out", authCli::logout);
    }

    /**
     * Opens the catalogue, starting from the list of all products.
     *
     * @param asCustomer true to let product details lead to the cart and review actions
     */
    private void openProducts(boolean asCustomer) {
        productCli.listProducts();
        Menu products = new Menu(inputReader, "=== Products ===", BACK)
                .header(productCli::printShownProducts)
                .screen("List products", productCli::listProducts);
        if (asCustomer) {
            products.screen("Product details",
                    () -> productMenu(productCli.chooseShownProduct()).run());
        } else {
            products.action("Product details", productCli::showProductDetails);
        }
        products.screen("Search products", productCli::search)
                .screen("Filter products", productCli::filterProducts)
                .screen("Sort products", productCli::sortProducts)
                .action("List categories", productCli::listCategories)
                .screen("Products of a category", productCli::listCategoryProducts)
                .run();
    }

    private Menu productMenu(Product product) {
        return new Menu(inputReader, "=== " + product.getName() + " ===", BACK)
                .header(() -> productCli.printProductDetails(product))
                .action("Add to cart", () -> cartCli.addToCart(product))
                .action("Write a review", () -> reviewCli.submitReview(product))
                .action("Rate a product", () -> reviewCli.rateProduct(product))
                .action("Show reviews", () -> reviewCli.listReviews(product));
    }

    private Menu cartMenu() {
        return new Menu(inputReader, "=== Cart ===", BACK)
                .action("Show", cartCli::showCart)
                .action("Change quantity", cartCli::changeQuantity)
                .action("Remove", cartCli::removeItem)
                .action("Clear", cartCli::clearCart)
                .action("Checkout", orderCli::checkout);
    }

    private Menu ordersMenu() {
        return new Menu(inputReader, "=== Orders ===", BACK)
                .action("My orders", orderCli::listOrders)
                .action("Order details", orderCli::showOrderDetails)
                .action("Pay a pending order", orderCli::payPendingOrder);
    }

    private Menu accountMenu() {
        return new Menu(inputReader, "=== Account ===", BACK)
                .action("My profile", accountCli::showProfile)
                .action("Edit contact info", accountCli::editContactInfo)
                .screen("Addresses", () -> addressesMenu().run());
    }

    private Menu addressesMenu() {
        return new Menu(inputReader, "=== Addresses ===", BACK)
                .action("Add address", accountCli::addAddress)
                .action("Edit address", accountCli::editAddress)
                .action("Remove address", accountCli::removeAddress);
    }
}
