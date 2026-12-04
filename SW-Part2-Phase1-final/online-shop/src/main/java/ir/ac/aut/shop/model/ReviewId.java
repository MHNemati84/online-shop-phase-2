package ir.ac.aut.shop.model;

public record ReviewId(String value) {
    public ReviewId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("شناسه نظر نمی‌تواند خالی باشد");
        }
    }
}
