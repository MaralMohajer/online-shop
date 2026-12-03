package org.example.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A customer's shopping cart.
 *
 * <p>Each product appears at most once; adding it again increases its quantity. The total
 * is never stored: it is always computed from the products' current prices, so a customer
 * has no way to enter a price.
 */
public class Cart {

    private final String ownerId;
    private final Map<String, CartItem> items;

    /**
     * Creates an empty cart for a customer.
     *
     * @param ownerId the id of the customer who owns the cart
     * @throws IllegalArgumentException if the owner id is missing
     */
    public Cart(String ownerId) {
        if (ownerId == null || ownerId.isBlank()) {
            throw new IllegalArgumentException("Cart owner must not be empty.");
        }
        this.ownerId = ownerId;
        this.items = new LinkedHashMap<>();
    }

    /**
     * Adds units of a product. If the product is already in the cart, the quantities are
     * added together.
     *
     * @param product  the product to add
     * @param quantity the number of units to add
     * @throws IllegalStateException if the product cannot be bought or the total quantity
     *     exceeds its stock
     */
    public void addProduct(Product product, Quantity quantity) {
        if (!product.isPurchasable()) {
            throw new IllegalStateException(
                    "Product " + product.getName() + " is not available for purchase.");
        }
        CartItem existing = items.get(product.getId());
        Quantity newQuantity = existing == null ? quantity : existing.quantity().plus(quantity);
        requireStock(product, newQuantity);
        items.put(product.getId(), new CartItem(product, newQuantity));
    }

    /**
     * Sets a new quantity for a product already in the cart.
     *
     * @param productId   the id of the product
     * @param newQuantity the new number of units
     * @throws IllegalArgumentException if the product is not in the cart
     * @throws IllegalStateException    if the quantity exceeds the product's stock
     */
    public void changeQuantity(String productId, Quantity newQuantity) {
        CartItem item = requireItem(productId);
        requireStock(item.product(), newQuantity);
        items.put(productId, item.withQuantity(newQuantity));
    }

    /**
     * Removes a product from the cart.
     *
     * @param productId the id of the product
     * @throws IllegalArgumentException if the product is not in the cart
     */
    public void removeProduct(String productId) {
        requireItem(productId);
        items.remove(productId);
    }

    /**
     * Removes every product from the cart.
     */
    public void clear() {
        items.clear();
    }

    /**
     * Computes the total price from the products' current prices.
     *
     * @return the total; zero for an empty cart
     */
    public Money totalAmount() {
        return items.values().stream()
                .map(CartItem::subtotal)
                .reduce(Money.ZERO, Money::add);
    }

    /**
     * Returns the lines of the cart.
     *
     * @return an unmodifiable copy of the cart items
     */
    public List<CartItem> getItems() {
        return List.copyOf(items.values());
    }

    /**
     * Tells whether the cart has no products.
     *
     * @return true if empty
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    /**
     * Returns the id of the customer who owns the cart.
     *
     * @return the owner id
     */
    public String getOwnerId() {
        return ownerId;
    }

    private CartItem requireItem(String productId) {
        CartItem item = items.get(productId);
        if (item == null) {
            throw new IllegalArgumentException("Product is not in the cart.");
        }
        return item;
    }

    private static void requireStock(Product product, Quantity quantity) {
        if (!product.hasStockFor(quantity)) {
            throw new IllegalStateException("Only " + product.getStock() + " units of "
                    + product.getName() + " are in stock; requested " + quantity.value() + ".");
        }
    }
}
