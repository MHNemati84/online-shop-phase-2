package ir.ac.aut.shop.model;

public record PaymentId(String value) {
    public PaymentId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("شناسه پرداخت نمی‌تواند خالی باشد");
        }
    }
}
