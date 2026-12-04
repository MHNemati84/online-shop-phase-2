package ir.ac.aut.shop.model;

/**
 * شیء مقداری قلم سفارش؛ تصویر لحظه‌ای از محصول هنگام ثبت سفارش.
 * ویرایش یا غیرفعال‌شدن محصول بعداً این قلم را تغییر نمی‌دهد.
 */
public record OrderLine(
        ProductId productId,
        String productName,
        String brand,
        Money unitPrice,
        Quantity quantity) {

    public OrderLine {
        if (productId == null || productName == null || productName.isBlank()
                || brand == null || brand.isBlank() || unitPrice == null || quantity == null) {
            throw new IllegalArgumentException("اجزای قلم سفارش نمی‌توانند خالی یا نامعتبر باشند");
        }
    }

    /**
     * EFFECTS: مبلغ این قلم سفارش را برمی‌گرداند؛ هیچ مقداری را تغییر نمی‌دهد.
     */
    public Money lineTotal() {
        return unitPrice.multiply(quantity.value());
    }

    public static OrderLine from(CartLine cartLine) {
        Product product = cartLine.product();
        return new OrderLine(
                product.id(),
                product.name(),
                product.brand(),
                product.price(),
                cartLine.quantity());
    }
}
