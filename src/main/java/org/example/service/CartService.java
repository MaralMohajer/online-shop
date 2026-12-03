package org.example.service;

import java.util.HashMap;
import java.util.Map;

import org.example.model.Cart;
import org.example.model.Product;
import org.example.model.Quantity;

/**
 * Manages customers' carts.
 *
 * <p>A cart is always looked up by the logged-in customer's id, so only its owner can reach
 * it.
 */
public class CartService {

    private final ProductService productService;
    private final Map<String, Cart> carts;

    /**
     * Creates the service.
     *
     * @param productService finds the products added to carts
     */
    public CartService(ProductService productService) {
        this.productService = productService;
        this.carts = new HashMap<>();
    }

    /**
     * Returns a customer's cart, creating an empty one on first use.
     *
     * @param customerId the customer id
     * @return the customer's cart
     */
    public Cart getCart(String customerId) {
        return carts.computeIfAbsent(customerId, Cart::new);
    }

    /**
     * Adds units of a product to a customer's cart.
     *
     * @param customerId the customer id
     * @param productId  the product id
     * @param quantity   the number of units to add
     * @throws IllegalArgumentException if the product is not found
     * @throws IllegalStateException    if the product cannot be bought or stock is too low
     */
    public void addToCart(String customerId, String productId, Quantity quantity) {
        Product product = productService.getActiveProduct(productId);
        getCart(customerId).addProduct(product, quantity);
    }

    /**
     * Sets a new quantity for a product in a customer's cart.
     *
     * @param customerId the customer id
     * @param productId  the product id
     * @param quantity   the new number of units
     * @throws IllegalArgumentException if the product is not in the cart
     * @throws IllegalStateException    if the stock is too low
     */
    public void changeQuantity(String customerId, String productId, Quantity quantity) {
        getCart(customerId).changeQuantity(productId, quantity);
    }

    /**
     * Removes a product from a customer's cart.
     *
     * @param customerId the customer id
     * @param productId  the product id
     * @throws IllegalArgumentException if the product is not in the cart
     */
    public void removeFromCart(String customerId, String productId) {
        getCart(customerId).removeProduct(productId);
    }

    /**
     * Removes every product from a customer's cart.
     *
     * @param customerId the customer id
     */
    public void clearCart(String customerId) {
        getCart(customerId).clear();
    }
}
