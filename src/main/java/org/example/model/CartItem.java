package org.example.model;

/**
 * One line of a cart: a product and how many units of it the customer wants.
 *
 * <p>The line refers to the live product, so its subtotal always uses the current price.
 * Changing the quantity creates a new line instead of modifying this one.
 *
 * @param product  the product in the cart
 * @param quantity the number of units
 */
public record CartItem(Product product, Quantity quantity) {

    /**
     * Validates that both parts are present.
     *
     * @throws IllegalArgumentException if the product or quantity is missing
     */
    public CartItem {
        if (product == null || quantity == null) {
            throw new IllegalArgumentException("Cart item needs a product and a quantity.");
        }
    }

    /**
     * Returns the identifier of the product in this line.
     *
     * @return the product id
     */
    public String productId() {
        return product.getId();
    }

    /**
     * Returns the current price of this line.
     *
     * @return the product's current price times the quantity
     */
    public Money subtotal() {
        return product.getPrice().multiply(quantity);
    }

    /**
     * Returns a copy of this line with a different quantity.
     *
     * @param newQuantity the new number of units
     * @return a new cart item for the same product
     */
    public CartItem withQuantity(Quantity newQuantity) {
        return new CartItem(product, newQuantity);
    }
}
