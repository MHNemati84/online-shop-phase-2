package ir.ac.aut.shop.model;

import java.time.LocalDateTime;

/**
 * موجودیت ثبت تغییر موجودی؛ سابقه حسابرسی انبار.
 */
public record StockChange(
        StockChangeId id,
        ProductId productId,
        int quantityChange,
        LocalDateTime createdAt) {

    public StockChange {
        if (id == null || productId == null || createdAt == null) {
            throw new IllegalArgumentException("اجزای ثبت موجودی نمی‌توانند خالی باشند");
        }
        if (quantityChange == 0) {
            throw new IllegalArgumentException("مقدار تغییر موجودی نمی‌تواند صفر باشد");
        }
    }
}
