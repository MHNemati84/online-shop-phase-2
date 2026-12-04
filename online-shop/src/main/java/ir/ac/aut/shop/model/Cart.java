package ir.ac.aut.shop.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * نوع داده انتزاعی سبد خرید؛ نگاشتی از شناسه محصول به قلم سبد.
 * مدل انتزاعی: مجموعه‌ای متناهی از محصولات که برای هر محصول تعدادی مثبت دارد.
 */
public class Cart {

    // RI: هر مقدار نقشه غیر null و شناسه محصول هر قلم برابر کلید آن است.
    private final Map<ProductId, CartLine> lines = new LinkedHashMap<>();
    private final UserId ownerId;

    public Cart(UserId ownerId) {
        if (ownerId == null) {
            throw new IllegalArgumentException("صاحب سبد خرید نمی‌تواند خالی باشد");
        }
        this.ownerId = ownerId;
        checkRep();
    }

    /**
     * REQUIRES: product و quantity غیر null باشند و مجموع تعداد جدید و تعداد فعلی
     * محصول در سبد از موجودی محصول بیشتر نشود.
     * MODIFIES: این سبد.
     * EFFECTS: تعداد محصول در سبد به اندازه quantity افزایش می‌یابد؛ اگر محصول جدید باشد
     * قلمی به سبد افزوده می‌شود. اقلام سایر محصولات تغییر نمی‌کنند.
     */
    public void addProduct(Product product, Quantity quantity) {
        if (product == null || quantity == null) {
            throw new IllegalArgumentException("محصول و تعداد نمی‌توانند خالی باشند");
        }
        CartLine existingLine = lines.get(product.id());
        int newQuantity;
        try {
            newQuantity = Math.addExact(quantity.value(), quantityOf(product.id()));
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("تعداد محصولات بیش از حد مجاز است", exception);
        }
        if (!product.hasSufficientStock(new Quantity(newQuantity))) {
            throw new IllegalArgumentException(
                    "تعداد درخواستی بیشتر از موجودی محصول است؛ موجودی: " + product.stock());
        }
        if (existingLine == null) {
            lines.put(product.id(), new CartLine(product, quantity));
        } else {
            lines.put(product.id(), new CartLine(product, existingLine.quantity().add(quantity)));
        }
        checkRep();
    }

    /**
     * REQUIRES: productId موجود در سبد باشد و newQuantity حداکثر برابر موجودی محصول باشد.
     * MODIFIES: این سبد.
     * EFFECTS: تعداد قلم موردنظر دقیقاً برابر newQuantity می‌شود؛ اقلام دیگر تغییر نمی‌کنند.
     */
    public void changeQuantity(ProductId productId, Quantity newQuantity) {
        if (productId == null || newQuantity == null) {
            throw new IllegalArgumentException("شناسه محصول و تعداد نمی‌توانند خالی باشند");
        }
        CartLine line = lines.get(productId);
        if (line == null) {
            throw new IllegalArgumentException("این محصول در سبد خرید وجود ندارد");
        }
        if (!line.product().hasSufficientStock(newQuantity)) {
            throw new IllegalArgumentException(
                    "تعداد درخواستی بیشتر از موجودی محصول است؛ موجودی: " + line.product().stock());
        }
        lines.put(productId, new CartLine(line.product(), newQuantity));
        checkRep();
    }

    /** Keep the remaining cart quantity after fulfillment without rechecking reduced stock. */
    public void retainQuantity(ProductId productId, Quantity remainingQuantity) {
        CartLine line = lines.get(productId);
        if (line != null) {
            lines.put(productId, new CartLine(line.product(), remainingQuantity));
        }
        checkRep();
    }

    /**
     * REQUIRES: productId غیر null باشد.
     * MODIFIES: این سبد.
     * EFFECTS: پس از فراخوانی، تعداد productId در سبد صفر است؛ حذف محصولی که
     * در سبد نیست سبد را تغییر نمی‌دهد.
     */
    public void removeProduct(ProductId productId) {
        lines.remove(productId);
        checkRep();
    }

    /**
     * MODIFIES: این سبد.
     * EFFECTS: پس از فراخوانی سبد کاملاً خالی است و مبلغ کل آن صفر است.
     */
    public void clear() {
        lines.clear();
        checkRep();
    }

    /**
     * REQUIRES: productId غیر null باشد.
     * EFFECTS: تعداد productId در این سبد را برمی‌گرداند؛ برای محصول غایب صفر است.
     */
    public int quantityOf(ProductId productId) {
        CartLine line = lines.get(productId);
        return line == null ? 0 : line.quantity().value();
    }

    /**
     * EFFECTS: جمع مبلغ کل اقلام سبد را که توسط سیستم محاسبه می‌شود برمی‌گرداند؛
     * برای سبد خالی صفر است.
     */
    public Money totalAmount() {
        return lines.values().stream()
                .map(CartLine::lineTotal)
                .reduce(Money.zero(), Money::add);
    }

    /**
     * EFFECTS: فهرست تغییرناپذیر اقلام سبد را برمی‌گرداند؛ تغییرات بعدی سبد
     * در این فهرست منعکس نمی‌شود.
     */
    public List<CartLine> lines() {
        return List.copyOf(lines.values());
    }

    /** Returns an independent cart with detached product copies. */
    public Cart snapshot() {
        Cart copy = new Cart(ownerId);
        for (CartLine line : lines.values()) {
            Product product = line.product().snapshot();
            copy.lines.put(product.id(), new CartLine(product, line.quantity()));
        }
        copy.checkRep();
        return copy;
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    public int lineCount() {
        return lines.size();
    }

    public UserId ownerId() {
        return ownerId;
    }

    private void checkRep() {
        for (Map.Entry<ProductId, CartLine> entry : lines.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null
                    || !entry.getValue().product().id().equals(entry.getKey())) {
                throw new IllegalStateException("ناوردایی نمایش سبد خرید نقض شده است");
            }
        }
    }
}
