package ir.ac.aut.shop.model;

public record StockChangeId(String value) {
    public StockChangeId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("شناسه تغییر موجودی نمی‌تواند خالی باشد");
        }
    }
}
