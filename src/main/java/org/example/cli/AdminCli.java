package org.example.cli;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.example.model.Category;
import org.example.model.Money;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.Product;
import org.example.model.ProductDetails;
import org.example.model.StockChange;
import org.example.model.User;
import org.example.service.AuthService;
import org.example.service.CategoryService;
import org.example.service.InventoryService;
import org.example.service.OrderService;
import org.example.service.ProductService;

/**
 * Terminal screens for admins: stock, products and orders.
 */
public class AdminCli {

    private static final String IMAGE_URL_SEPARATOR = ",";

    private final AuthService authService;
    private final ProductService productService;
    private final InventoryService inventoryService;
    private final CategoryService categoryService;
    private final OrderService orderService;
    private final InputReader inputReader;

    /**
     * Creates the screens.
     *
     * @param authService     provides the logged-in admin
     * @param productService  manages products
     * @param inventoryService changes stock and records its history
     * @param categoryService provides categories for new products
     * @param orderService    lists all orders
     * @param inputReader     reads user input
     */
    public AdminCli(AuthService authService, ProductService productService,
                    InventoryService inventoryService, CategoryService categoryService,
                    OrderService orderService,
                    InputReader inputReader) {
        this.authService = authService;
        this.productService = productService;
        this.inventoryService = inventoryService;
        this.categoryService = categoryService;
        this.orderService = orderService;
        this.inputReader = inputReader;
    }

    /**
     * Shows the current stock of every product (DS28).
     */
    public void showStock() {
        List<Product> products = productService.listAllProducts(authService.requireAdmin());
        System.out.println("-- Stock --");
        if (products.isEmpty()) {
            System.out.println("No products yet.");
        }
        products.forEach(product -> System.out.println("- " + describe(product)));
    }

    /**
     * Increases or decreases a product's stock (DS29, DS29b).
     */
    public void changeStock() {
        User admin = authService.requireAdmin();
        Product product = chooseProduct(productService.listAllProducts(admin));
        int delta = inputReader.readInt("Change (positive to add, negative to remove): ");
        StockChange change = inventoryService.changeStock(admin, product.getId(), delta);
        System.out.println("Stock of " + product.getName() + " is now "
                + change.stockAfter() + ".");
    }

    /**
     * Creates a new product (DS33).
     */
    public void createProduct() {
        User admin = authService.requireAdmin();
        System.out.println("-- New product --");
        ProductDetails details = readProductDetails();
        int initialStock = inputReader.readInt("Initial stock: ");
        Product product = productService.createProduct(admin, details, initialStock);
        System.out.println("Product " + product.getName() + " was created.");
    }

    /**
     * Replaces a product's information (DS34).
     */
    public void editProduct() {
        User admin = authService.requireAdmin();
        Product product = chooseProduct(productService.listAllProducts(admin));
        System.out.println("-- Enter the new information for " + product.getName() + " --");
        productService.updateProduct(admin, product.getId(), readProductDetails());
        System.out.println("The product was updated.");
    }

    /**
     * Deactivates a product so it can no longer be bought (DS35).
     */
    public void deactivateProduct() {
        User admin = authService.requireAdmin();
        List<Product> activeProducts = productService.listAllProducts(admin).stream()
                .filter(Product::isActive)
                .toList();
        Product product = chooseProduct(activeProducts);
        productService.deactivateProduct(admin, product.getId());
        System.out.println(product.getName() + " was deactivated.");
    }

    /**
     * Lists all orders, optionally filtered by status, without payment details (DS36).
     */
    public void manageOrders() {
        User admin = authService.requireAdmin();
        List<Optional<OrderStatus>> statusChoices = Stream.concat(
                        Stream.of(Optional.<OrderStatus>empty()),
                        Arrays.stream(OrderStatus.values()).map(Optional::of))
                .toList();
        Optional<OrderStatus> status = inputReader.readChoice("Show orders with status:",
                statusChoices, choice -> choice.map(Enum::name).orElse("All orders"));
        List<Order> orders = orderService.listAllOrders(admin, status.orElse(null));
        System.out.println("-- Orders --");
        if (orders.isEmpty()) {
            System.out.println("No orders found.");
        }
        orders.forEach(order -> System.out.println("- " + order.getCreatedAt().toLocalDate()
                + " | " + order.getItems().size() + " item(s) | total "
                + order.totalAmount().amount() + " | " + order.getStatus()));
    }

    private ProductDetails readProductDetails() {
        String name = inputReader.readLine("Name: ");
        String description = inputReader.readOptional("Description (Enter to skip): ")
                .orElse("");
        String brand = inputReader.readLine("Brand: ");
        Money price = Money.of(inputReader.readLine("Price: "));
        Category category = inputReader.readChoice("Choose a category:",
                categoryService.listActiveCategories(), Category::getName);
        List<String> imageUrls = inputReader
                .readOptional("Image URLs, separated by commas (Enter to skip): ")
                .map(AdminCli::splitImageUrls)
                .orElse(List.of());
        return new ProductDetails(name, description, brand, price, category, imageUrls);
    }

    private Product chooseProduct(List<Product> products) {
        return inputReader.readChoice("Choose a product:", products, AdminCli::describe);
    }

    private static List<String> splitImageUrls(String text) {
        return Arrays.stream(text.split(IMAGE_URL_SEPARATOR))
                .map(String::trim)
                .filter(url -> !url.isEmpty())
                .toList();
    }

    private static String describe(Product product) {
        String state = product.isActive() ? "active" : "inactive";
        return product.getName() + " | stock " + product.getStock() + " | " + state;
    }
}
