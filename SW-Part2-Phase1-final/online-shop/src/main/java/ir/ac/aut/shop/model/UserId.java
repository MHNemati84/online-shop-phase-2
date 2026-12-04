package ir.ac.aut.shop.model;

public record UserId(String value) {
    public UserId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("شناسه کاربر نمی‌تواند خالی باشد");
        }
    }
}
