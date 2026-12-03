package org.example.cli;

import java.util.List;

import org.example.model.Category;
import org.example.model.Money;
import org.example.model.Product;
import org.example.model.ProductFilter;
import org.example.model.ProductSortType;
import org.example.model.Rating;
import org.example.model.Review;
import org.example.service.CategoryService;
import org.example.service.ProductService;
import org.example.service.ReviewService;

/**
 * Terminal screens for browsing the catalogue: lists, details, search, filter, sort and
 * categories.
 *
 * <p>The screens share one "current list" of products. Listing, searching, filtering and
 * choosing a category replace it, sorting reorders it, and product details are chosen from
 * it, so the user can for example sort their search results and then open one of them.
 */
public class ProductCli {

    private static final String RATING_FORMAT = "%.1f";
    private static final String NO_PRODUCTS = "No products found.";

    private final ProductService productService;
    private final CategoryService categoryService;
    private final ReviewService reviewService;
    private final InputReader inputReader;

    private List<Product> shownProducts;
    private String shownDescription;
    private String emptyMessage;
    private ProductSortType sortType;

    /**
     * Creates the screens.
     *
     * @param productService  provides the products
     * @param categoryService provides the categories
     * @param reviewService   provides product reviews
     * @param inputReader     reads user input
     */
    public ProductCli(ProductService productService, CategoryService categoryService,
                      ReviewService reviewService, InputReader inputReader) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.reviewService = reviewService;
        this.inputReader = inputReader;
        this.shownProducts = List.of();
        this.shownDescription = "";
        this.emptyMessage = NO_PRODUCTS;
    }

    /**
     * Makes the current list show all active products, unsorted (DS08).
     */
    public void listProducts() {
        sortType = null;
        show("all products", productService.listActiveProducts(), NO_PRODUCTS);
    }

    /**
     * Prints the current list with numbers, so that a product can be chosen from it.
     */
    public void printShownProducts() {
        String sorted = sortType == null ? "" : ", " + describe(sortType).toLowerCase();
        System.out.println("Showing: " + shownDescription + sorted
                + " (" + shownProducts.size() + ")");
        if (shownProducts.isEmpty()) {
            System.out.println("  " + emptyMessage);
        }
        for (int i = 0; i < shownProducts.size(); i++) {
            System.out.printf("  %d) %s%n", i + 1, summarize(shownProducts.get(i)));
        }
        System.out.println();
    }

    /**
     * Asks for one product of the current list.
     *
     * @return the chosen product
     * @throws IllegalArgumentException if the current list is empty
     */
    public Product chooseShownProduct() {
        return inputReader.readListedChoice("Product number: ", shownProducts);
    }

    /**
     * Shows one product of the current list with its rating and reviews (DS09).
     */
    public void showProductDetails() {
        Product product = chooseShownProduct();
        System.out.println("-- " + product.getName() + " --");
        printProductDetails(product);
    }

    /**
     * Prints one product with its rating and reviews (DS09).
     *
     * @param product the product to show
     */
    public void printProductDetails(Product product) {
        System.out.println("Description: " + product.getDescription());
        System.out.println("Brand:       " + product.getBrand());
        System.out.println("Price:       " + product.getPrice().amount());
        System.out.println("Stock:       " + product.getStock());
        System.out.println("Category:    " + product.getCategory().getName());
        System.out.println("Images:      " + String.join(", ", product.getImageUrls()));
        System.out.println("Rating:      " + formatRating(product));
        String availability = product.isPurchasable() ? "available" : "not available";
        System.out.println("Purchase:    " + availability);
        printReviews(reviewService.listReviews(product.getId()));
        System.out.println();
    }

    /**
     * Searches products by text and makes the results, or a not-found message, the current
     * list (DS10, DS10b).
     */
    public void search() {
        String query = inputReader.readLine("Search for (max "
                + ProductService.MAX_QUERY_LENGTH + " characters): ");
        List<Product> results = productService.search(query);
        show("search \"" + query.trim() + "\"", results,
                "No products found for \"" + query.trim() + "\".");
    }

    /**
     * Filters products by category, price, brand, rating and stock (DS11).
     */
    public void filterProducts() {
        System.out.println("-- Filter products (Enter = no limit) --");
        String categoryId = askYesNo("Filter by category?") ? chooseCategory().getId() : null;
        Money minPrice = inputReader.readOptional("Minimum price: ").map(Money::of)
                .orElse(null);
        Money maxPrice = inputReader.readOptional("Maximum price: ").map(Money::of)
                .orElse(null);
        String brand = inputReader.readOptional("Brand: ").orElse(null);
        Rating minRating = inputReader.readOptional("Minimum rating (" + Rating.MIN + "-"
                + Rating.MAX + "): ").map(ProductCli::toRating).orElse(null);
        boolean inStockOnly = askYesNo("Only products in stock?");
        ProductFilter filter =
                new ProductFilter(categoryId, minPrice, maxPrice, brand, minRating, inStockOnly);
        show("filtered products", productService.filter(filter), NO_PRODUCTS);
    }

    /**
     * Puts the current list in a chosen order (DS12). Later lists keep this order until
     * "List products" is chosen again.
     */
    public void sortProducts() {
        sortType = inputReader.readChoice("Sort by:",
                List.of(ProductSortType.values()), ProductCli::describe);
        shownProducts = productService.sort(shownProducts, sortType);
    }

    /**
     * Lists the active categories (DS13).
     */
    public void listCategories() {
        List<Category> categories = categoryService.listActiveCategories();
        System.out.println("-- Categories --");
        if (categories.isEmpty()) {
            System.out.println("No categories yet.");
        }
        categories.forEach(category -> System.out.println("- " + category.getName()));
    }

    /**
     * Makes the active products of a chosen category the current list (DS14, DS14b).
     */
    public void listCategoryProducts() {
        Category category = chooseCategory();
        show("category " + category.getName(), productService.listByCategory(category.getId()),
                "No products found in " + category.getName() + ".");
    }

    private void show(String description, List<Product> products, String messageIfEmpty) {
        shownDescription = description;
        shownProducts = sortType == null ? products : productService.sort(products, sortType);
        emptyMessage = messageIfEmpty;
    }

    private static String summarize(Product product) {
        return product.getName() + " | " + product.getBrand()
                + " | price " + product.getPrice().amount()
                + " | stock " + product.getStock()
                + " | rating " + formatRating(product);
    }

    private static void printReviews(List<Review> reviews) {
        System.out.println("Reviews:");
        if (reviews.isEmpty()) {
            System.out.println("  (no reviews yet)");
        }
        // Authors are not shown so that customers' personal data stays private (DS32).
        reviews.forEach(review -> System.out.println(
                "  [" + review.getCreatedAt().toLocalDate() + "] " + review.getText()));
    }

    private Category chooseCategory() {
        return inputReader.readChoice("Choose a category:",
                categoryService.listActiveCategories(), Category::getName);
    }

    private boolean askYesNo(String question) {
        return inputReader.readChoice(question, List.of(true, false),
                answer -> answer ? "Yes" : "No");
    }

    private static String formatRating(Product product) {
        return String.format(RATING_FORMAT, product.averageRating())
                + " (" + product.getRatingCount() + " ratings)";
    }

    private static Rating toRating(String text) {
        try {
            return new Rating(Integer.parseInt(text));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Rating must be a whole number: " + text, e);
        }
    }

    private static String describe(ProductSortType sortType) {
        return switch (sortType) {
            case CHEAPEST -> "Cheapest first";
            case MOST_EXPENSIVE -> "Most expensive first";
            case NEWEST -> "Newest first";
            case MOST_POPULAR -> "Most popular first";
            case TOP_RATED -> "Top rated first";
        };
    }
}
