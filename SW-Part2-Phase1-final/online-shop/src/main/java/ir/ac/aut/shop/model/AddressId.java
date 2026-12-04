package ir.ac.aut.shop.model;

public record AddressId(String value) {
    public AddressId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("شناسه آدرس نمی‌تواند خالی باشد");
        }
    }
}
