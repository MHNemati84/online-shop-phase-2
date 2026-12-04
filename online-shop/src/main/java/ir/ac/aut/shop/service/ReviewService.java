package ir.ac.aut.shop.service;

import ir.ac.aut.shop.model.ProductId;
import ir.ac.aut.shop.model.Rating;
import ir.ac.aut.shop.model.Review;
import ir.ac.aut.shop.model.ReviewId;
import ir.ac.aut.shop.model.UserId;
import ir.ac.aut.shop.service.exception.ReviewNotAllowedException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * سرویس نظرات و امتیازدهی؛ تنها خریداران واقعی محصول می‌توانند نظر ثبت کنند.
 */
public class ReviewService implements ReviewReader {

    private static final int MAX_COMMENT_LENGTH = 500;

    private final UserService userService;
    private final ProductService productService;
    private final PurchaseHistory purchaseHistory;
    private final Map<ReviewId, Review> reviewsById = new HashMap<>();
    private long nextReviewIdValue = 1;

    public ReviewService(UserService userService, ProductService productService,
                         PurchaseHistory purchaseHistory) {
        this.userService = userService;
        this.productService = productService;
        this.purchaseHistory = purchaseHistory;
    }

    /**
     * REQUIRES: کاربر وارد حساب شده، محصول را در سفارشی پرداخت‌شده خریده باشد و
     * متن نظر غیرخالی و حداکثر ۵۰۰ کاراکتر باشد؛ امتیاز می‌تواند ثبت نشود.
     * EFFECTS: نظر ثبت می‌شود؛ در صورت وجود امتیاز، میانگین محصول نیز به‌روز می‌شود.
     */
    public Review addReview(UserId authorId, ProductId productId,
                            Rating rating, String commentText) {
        requirePurchasedProduct(authorId, productId);
        if (commentText == null || commentText.isBlank()) {
            throw new ReviewNotAllowedException("متن نظر نمی‌تواند خالی باشد");
        }
        if (commentText.length() > MAX_COMMENT_LENGTH) {
            throw new ReviewNotAllowedException("متن نظر نمی‌تواند بیش از ۵۰۰ کاراکتر باشد");
        }
        Review review = new Review(
                new ReviewId("R-" + nextReviewIdValue++),
                authorId,
                productId,
                rating,
                commentText.trim(),
                LocalDateTime.now());
        reviewsById.put(review.id(), review);
        if (rating != null) {
            productService.findStoredProduct(productId).recordRating(rating);
        }
        return review;
    }

    /**
     * REQUIRES: کاربر وارد حساب شده و محصول را خریده باشد.
     * EFFECTS: امتیاز ثبت و میانگین امتیاز محصول به‌روز می‌شود.
     */
    public void addRating(UserId authorId, ProductId productId, Rating rating) {
        requirePurchasedProduct(authorId, productId);
        productService.findStoredProduct(productId).recordRating(rating);
    }

    /**
     * EFFECTS: نظرات ثبت‌شده و معتبر محصول را برمی‌گرداند؛
     * بدون نمایش اطلاعات شخصی نویسندگان.
     */
    @Override
    public List<Review> reviewsOf(ProductId productId) {
        List<Review> productReviews = new ArrayList<>();
        for (Review review : reviewsById.values()) {
            if (review.productId().equals(productId)) {
                productReviews.add(review);
            }
        }
        return List.copyOf(productReviews);
    }

    /**
     * EFFECTS: نام مستعارشده نویسنده نظر را برمی‌گرداند تا اطلاعات شخصی
     * کاربران دیگر نمایش داده نشود.
     */
    @Override
    public String maskedDisplayName(UserId authorId) {
        String fullName = userService.requireUser(authorId).fullName();
        return fullName.isBlank() ? "کاربر فروشگاه" : fullName.charAt(0) + "***";
    }

    private void requirePurchasedProduct(UserId authorId, ProductId productId) {
        productService.findProduct(productId);
        if (!purchaseHistory.hasPurchased(authorId, productId)) {
            throw new ReviewNotAllowedException(
                    "ثبت نظر و امتیاز تنها برای محصولات خریداری‌شده امکان‌پذیر است");
        }
    }
}
