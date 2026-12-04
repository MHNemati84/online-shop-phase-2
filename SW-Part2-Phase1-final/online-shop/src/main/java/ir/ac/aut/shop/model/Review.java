package ir.ac.aut.shop.model;

import java.time.LocalDateTime;

/**
 * موجودیت نظر و امتیاز ثبت‌شده برای یک محصول.
 */
public record Review(
        ReviewId id,
        UserId authorId,
        ProductId productId,
        Rating rating,
        String commentText,
        LocalDateTime createdAt) {

    public Review {
        if (id == null || authorId == null || productId == null || createdAt == null) {
            throw new IllegalArgumentException("شناسه‌ها و تاریخ نظر نمی‌توانند خالی باشند");
        }
        if (commentText == null || commentText.isBlank()) {
            throw new IllegalArgumentException("متن نظر نمی‌تواند خالی باشد");
        }
        commentText = commentText.trim();
    }
}
