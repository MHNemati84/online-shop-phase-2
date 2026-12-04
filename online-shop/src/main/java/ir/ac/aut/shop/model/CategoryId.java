package ir.ac.aut.shop.model;

public record CategoryId(String value) {
    public CategoryId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("شناسه دسته‌بندی نمی‌تواند خالی باشد");
        }
    }
}
