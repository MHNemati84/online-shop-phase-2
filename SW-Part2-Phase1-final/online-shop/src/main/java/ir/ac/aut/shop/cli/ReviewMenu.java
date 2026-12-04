package ir.ac.aut.shop.cli;

import ir.ac.aut.shop.model.ProductId;
import ir.ac.aut.shop.model.Rating;
import ir.ac.aut.shop.model.Review;
import ir.ac.aut.shop.model.User;
import ir.ac.aut.shop.service.ProductService;
import ir.ac.aut.shop.service.ReviewService;
import ir.ac.aut.shop.service.exception.ShopException;

import java.util.List;

/**
 * منوی مشاهده نظرات و ثبت نظر و امتیاز برای محصولات خریداری‌شده.
 */
public class ReviewMenu {

    private final ConsoleIo io;
    private final ProductService productService;
    private final ReviewService reviewService;

    public ReviewMenu(ConsoleIo io, ProductService productService, ReviewService reviewService) {
        this.io = io;
        this.productService = productService;
        this.reviewService = reviewService;
    }

    public void show(User user) {
        while (true) {
            io.printSeparator();
            io.printLine("=== نظرات و امتیازدهی ===");
            io.printLine("1. مشاهده نظرات یک محصول");
            io.printLine("2. ثبت نظر و امتیاز");
            io.printLine("3. ثبت تنها امتیاز");
            io.printLine("0. بازگشت");
            int choice = io.readInt("گزینه موردنظر را انتخاب کنید:");
            switch (choice) {
                case 1 -> viewReviews();
                case 2 -> addReview(user);
                case 3 -> addRating(user);
                case 0 -> {
                    return;
                }
                default -> io.printError("گزینه انتخابی معتبر نیست.");
            }
        }
    }

    private void viewReviews() {
        try {
            ProductId productId = new ProductId(io.readNonEmptyLine("شناسه محصول:"));
            productService.findProduct(productId);
            List<Review> reviews = reviewService.reviewsOf(productId);
            if (reviews.isEmpty()) {
                io.printLine("هنوز نظری برای این محصول ثبت نشده است.");
                return;
            }
            for (Review review : reviews) {
                io.printLine("- " + reviewService.maskedDisplayName(review.authorId())
                        + (review.rating() == null ? " (بدون امتیاز): "
                                : " (امتیاز " + review.rating().stars() + " از ۵): ")
                        + review.commentText());
            }
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private void addReview(User user) {
        try {
            ProductId productId = new ProductId(io.readNonEmptyLine("شناسه محصول:"));
            String ratingText = io.readLine(
                    "امتیاز اختیاری (۱ تا ۵؛ برای ثبت فقط نظر خالی بگذارید):");
            Rating rating = ratingText.isBlank() ? null : new Rating(Integer.parseInt(ratingText));
            String commentText = io.readNonEmptyLine("متن نظر (حداکثر ۵۰۰ کاراکتر):");
            Review review = reviewService.addReview(
                    user.id(), productId, rating, commentText);
            io.printLine("نظر شما با شناسه " + review.id().value()
                    + " ثبت شد؛ سپاس از بازخورد شما.");
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private void addRating(User user) {
        try {
            ProductId productId = new ProductId(io.readNonEmptyLine("شناسه محصول:"));
            int stars = io.readInt("امتیاز (۱ تا ۵):");
            reviewService.addRating(user.id(), productId, new Rating(stars));
            io.printLine("امتیاز شما ثبت شد؛ سپاس از بازخورد شما.");
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }
}
