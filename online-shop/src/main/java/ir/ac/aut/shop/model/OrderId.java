package ir.ac.aut.shop.model;

public record OrderId(String value) {
    public OrderId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("شناسه سفارش نمی‌تواند خالی باشد");
        }
    }
}
