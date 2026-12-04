package org.example.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.example.model.Category;
import org.example.model.Product;
import org.example.model.ProductDetails;
import org.example.model.ProductFilter;
import org.example.model.ProductSortType;
import org.example.model.User;

/**
 * Manages the product catalogue: browsing for customers and management for admins.
 *
 * <p>Customers only ever see active products.
 */
public class ProductService {

    /** The longest allowed search text, in characters. */
    public static final int MAX_QUERY_LENGTH = 100;

    private final CategoryService categoryService;
    private final Map<String, Product> products;

    /**
     * Creates the service.
     *
     * @param categoryService validates categories used in filters and listings
     */
    public ProductService(CategoryService categoryService) {
        this.categoryService = categoryService;
        this.products = new LinkedHashMap<>();
    }

    /**
     * Returns the products customers can see.
     *
     * @return an unmodifiable list of active products
     */
    public List<Product> listActiveProducts() {
        return products.values().stream()
                .filter(Product::isActive)
                .toList();
    }

    /**
     * Returns an active product by id.
     *
     * @param productId the product id
     * @return the product
     * @throws IllegalArgumentException if no active product has this id
     */
    public Product getActiveProduct(String productId) {
        Product product = getProduct(productId);
        if (!product.isActive()) {
            throw new IllegalArgumentException("Product not found.");
        }
        return product;
    }

    /**
     * Returns a product by id, whether active or not.
     *
     * @param productId the product id
     * @return the product
     * @throws IllegalArgumentException if no product has this id
     */
    public Product getProduct(String productId) {
        Product product = products.get(productId);
        if (product == null) {
            throw new IllegalArgumentException("Product not found.");
        }
        return product;
    }

    /**
     * Searches active products by name, description or brand.
     *
     * @param query the search text
     * @return the matching products; empty if none match
     * @throws IllegalArgumentException if the text is empty or longer than
     *     {@link #MAX_QUERY_LENGTH}
     */
    public List<Product> search(String query) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Search text must not be empty.");
        }
        if (query.length() > MAX_QUERY_LENGTH) {
            throw new IllegalArgumentException(
                    "Search text must be at most " + MAX_QUERY_LENGTH + " characters.");
        }
        return listActiveProducts().stream()
                .filter(product -> product.matchesSearch(query))
                .toList();
    }

    /**
     * Returns the active products that meet a filter.
     *
     * @param filter the filter criteria
     * @return the matching products
     * @throws IllegalArgumentException if the filter is missing or its category does not exist
     */
    public List<Product> filter(ProductFilter filter) {
        if (filter == null) {
            throw new IllegalArgumentException("Filter must not be empty.");
        }
        if (filter.categoryId() != null) {
            // Only existing categories may be chosen, so an unknown one is an error, not
            // just an empty result.
            categoryService.getActiveCategory(filter.categoryId());
        }
        return listActiveProducts().stream()
                .filter(product -> product.matches(filter))
                .toList();
    }

    /**
     * Returns a sorted copy of a product list.
     *
     * @param products the products to sort
     * @param sortType the sort order
     * @return a new sorted list
     * @throws IllegalArgumentException if the sort type is missing
     */
    public List<Product> sort(List<Product> products, ProductSortType sortType) {
        if (sortType == null) {
            throw new IllegalArgumentException("Sort type must not be empty.");
        }
        return products.stream()
                .sorted(sortType.comparator())
                .toList();
    }

    /**
     * Returns the active products of an active category.
     *
     * @param categoryId the category id
     * @return the category's active products; empty if it has none
     * @throws IllegalArgumentException if the category does not exist
     */
    public List<Product> listByCategory(String categoryId) {
        Category category = categoryService.getActiveCategory(categoryId);
        return listActiveProducts().stream()
                .filter(product -> product.getCategory().getId().equals(category.getId()))
                .toList();
    }

    /**
     * Creates a product.
     *
     * @param admin        the acting user, who must be an admin
     * @param details      the product information
     * @param initialStock the starting stock
     * @return the new product
     * @throws IllegalStateException    if the user is not an admin
     * @throws IllegalArgumentException if the details, category or stock are invalid
     */
    public Product createProduct(User admin, ProductDetails details, int initialStock) {
        requireAdmin(admin);
        requireActiveCategory(details);
        Product product = new Product(details, initialStock);
        products.put(product.getId(), product);
        return product;
    }

    /**
     * Replaces a product's information.
     *
     * @param admin     the acting user, who must be an admin
     * @param productId the product id
     * @param details   the new information
     * @throws IllegalStateException    if the user is not an admin
     * @throws IllegalArgumentException if the product, details or category are invalid
     */
    public void updateProduct(User admin, String productId, ProductDetails details) {
        requireAdmin(admin);
        requireActiveCategory(details);
        getProduct(productId).updateDetails(details);
    }

    /**
     * Returns every product, active or not.
     *
     * @param admin the acting user, who must be an admin
     * @return an unmodifiable list of all products
     * @throws IllegalStateException if the user is not an admin
     */
    public List<Product> listAllProducts(User admin) {
        requireAdmin(admin);
        return List.copyOf(products.values());
    }

    /**
     * Deactivates a product so it can no longer be bought.
     *
     * @param admin     the acting user, who must be an admin
     * @param productId the product id
     * @throws IllegalStateException    if the user is not an admin
     * @throws IllegalArgumentException if the product is unknown
     */
    public void deactivateProduct(User admin, String productId) {
        requireAdmin(admin);
        getProduct(productId).deactivate();
    }

    private void requireAdmin(User user) {
        if (user == null || !user.isAdmin()) {
            throw new IllegalStateException("Only admins can manage products.");
        }
    }

    private void requireActiveCategory(ProductDetails details) {
        if (details == null) {
            throw new IllegalArgumentException("Product details must not be empty.");
        }
        categoryService.getActiveCategory(details.category().getId());
    }
}
