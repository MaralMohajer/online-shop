package org.example.cli;

import org.example.model.Cart;
import org.example.model.CartItem;
import org.example.model.Product;
import org.example.model.Quantity;
import org.example.service.AuthService;
import org.example.service.CartService;

/**
 * Terminal screens for the logged-in customer's cart.
 */
public class CartCli {

    private final AuthService authService;
    private final CartService cartService;
    private final InputReader inputReader;

    /**
     * Creates the screens.
     *
     * @param authService    provides the logged-in customer
     * @param cartService    manages the cart
     * @param inputReader    reads user input
     */
    public CartCli(AuthService authService, CartService cartService,
                   InputReader inputReader) {
        this.authService = authService;
        this.cartService = cartService;
        this.inputReader = inputReader;
    }

    /**
     * Shows the cart lines and the total computed by the system (DS16).
     */
    public void showCart() {
        Cart cart = cartService.getCart(customerId());
        System.out.println("-- My cart --");
        if (cart.isEmpty()) {
            System.out.println("Your cart is empty.");
        }
        for (CartItem item : cart.getItems()) {
            System.out.println("- " + describe(item));
        }
        System.out.println("Total: " + cart.totalAmount().amount());
    }

    /**
     * Adds the given product to the cart; adding it again increases its quantity (DS15, DS15b).
     *
     * @param product the product to add
     */
    public void addToCart(Product product) {
        String customerId = customerId();
        Quantity quantity = new Quantity(inputReader.readInt("Quantity: "));
        cartService.addToCart(customerId, product.getId(), quantity);
        System.out.println(product.getName() + " was added to your cart.");
    }

    /**
     * Changes the quantity of a product in the cart (DS17).
     */
    public void changeQuantity() {
        String customerId = customerId();
        CartItem item = chooseItem(customerId);
        Quantity quantity = new Quantity(inputReader.readInt("New quantity: "));
        cartService.changeQuantity(customerId, item.productId(), quantity);
        System.out.println("The quantity was updated.");
    }

    /**
     * Removes a product from the cart (DS18).
     */
    public void removeItem() {
        String customerId = customerId();
        CartItem item = chooseItem(customerId);
        cartService.removeFromCart(customerId, item.productId());
        System.out.println(item.product().getName() + " was removed from your cart.");
    }

    /**
     * Removes every product from the cart (DS19).
     */
    public void clearCart() {
        String customerId = customerId();
        cartService.clearCart(customerId);
        System.out.println("Your cart is now empty. Total: "
                + cartService.getCart(customerId).totalAmount().amount());
    }

    private String customerId() {
        return authService.requireLoggedIn().getId();
    }

    private CartItem chooseItem(String customerId) {
        Cart cart = cartService.getCart(customerId);
        if (cart.isEmpty()) {
            throw new IllegalStateException("Your cart is empty.");
        }
        return inputReader.readChoice("Choose a product in your cart:", cart.getItems(),
                CartCli::describe);
    }

    private static String describe(CartItem item) {
        return item.product().getName() + " x " + item.quantity().value()
                + " (unit price " + item.product().getPrice().amount()
                + ") = " + item.subtotal().amount();
    }
}
