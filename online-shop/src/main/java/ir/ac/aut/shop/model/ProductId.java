package ir.ac.aut.shop.model;

public record ProductId(String value) {
    public ProductId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("شناسه محصول نمی‌تواند خالی باشد");
        }
    }
}
