package ir.ac.aut.shop.service;

import ir.ac.aut.shop.model.ProductId;
import ir.ac.aut.shop.model.Review;
import ir.ac.aut.shop.model.UserId;

import java.util.List;

/** Read operations needed by the storefront to display product reviews. */
public interface ReviewReader {

    List<Review> reviewsOf(ProductId productId);

    String maskedDisplayName(UserId authorId);
}
