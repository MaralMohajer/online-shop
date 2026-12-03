package org.example.cli;

import java.util.List;

import org.example.model.Product;
import org.example.model.Rating;
import org.example.model.Review;
import org.example.service.AuthService;
import org.example.service.ReviewService;

/**
 * Terminal screens for writing reviews, rating products and reading reviews.
 */
public class ReviewCli {

    private final AuthService authService;
    private final ReviewService reviewService;
    private final InputReader inputReader;

    /**
     * Creates the screens.
     *
     * @param authService    provides the logged-in customer
     * @param reviewService  stores reviews and ratings
     * @param inputReader    reads user input
     */
    public ReviewCli(AuthService authService, ReviewService reviewService,
                     InputReader inputReader) {
        this.authService = authService;
        this.reviewService = reviewService;
        this.inputReader = inputReader;
    }

    /**
     * Writes a review for a product the customer bought (DS30).
     *
     * @param product the product to review
     */
    public void submitReview(Product product) {
        String customerId = authService.requireLoggedIn().getId();
        String text = inputReader.readLine("Your review (max "
                + Review.MAX_TEXT_LENGTH + " characters): ");
        reviewService.submitReview(customerId, product.getId(), text);
        System.out.println("Thank you! Your review was saved.");
    }

    /**
     * Rates a product the customer bought; a new rating replaces the old one (DS31).
     *
     * @param product the product to rate
     */
    public void rateProduct(Product product) {
        String customerId = authService.requireLoggedIn().getId();
        Rating rating = new Rating(inputReader.readInt(
                "Your rating (" + Rating.MIN + "-" + Rating.MAX + "): "));
        reviewService.rateProduct(customerId, product.getId(), rating);
        System.out.println("Thank you! Your rating was saved.");
    }

    /**
     * Shows the reviews of a product without their authors' personal data (DS32).
     *
     * @param product the product whose reviews are shown
     */
    public void listReviews(Product product) {
        List<Review> reviews = reviewService.listReviews(product.getId());
        System.out.println("-- Reviews of " + product.getName() + " --");
        if (reviews.isEmpty()) {
            System.out.println("No reviews yet.");
        }
        reviews.forEach(review -> System.out.println(
                "[" + review.getCreatedAt().toLocalDate() + "] " + review.getText()));
    }
}
