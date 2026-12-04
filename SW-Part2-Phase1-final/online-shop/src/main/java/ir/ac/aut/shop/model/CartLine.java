package ir.ac.aut.shop.model;

/**
 * شیء مقداری قلم سبد خرید؛ یک محصول با تعداد مشخص.
 */
public record CartLine(Product product, Quantity quantity) {

    public CartLine {
        if (product == null || quantity == null) {
            throw new IllegalArgumentException("محصول و تعداد قلم سبد نمی‌توانند خالی باشند");
        }
    }

    /**
     * EFFECTS: مبلغ این قلم (قیمت واحد ضربدر تعداد) را برمی‌گرداند؛ هیچ مقداری را تغییر نمی‌دهد.
     */
    public Money lineTotal() {
        return product.price().multiply(quantity.value());
    }
}
