package ir.ac.aut.shop.model;

import java.time.LocalDateTime;
import java.util.List;

/**
 * موجودیت محصول؛ اطلاعات کامل یک کالای فروشگاه به همراه موجودی و وضعیت فعالیت.
 */
public class Product {

    private final ProductId id;
    private final LocalDateTime createdAt;
    private ProductDetails details;
    private int stock;
    private boolean active;
    private int salesCount;
    private int ratingSum;
    private int ratingCount;

    /**
     * REQUIRES: details معتبر و initialStock نامنفی باشد.
     * EFFECTS: محصولی فعال با شناسه و تاریخ ایجاد داده‌شده ساخته می‌شود.
     */
    public Product(ProductId id, ProductDetails details, int initialStock,
                   LocalDateTime createdAt) {
        if (id == null || details == null || createdAt == null) {
            throw new IllegalArgumentException(
                    "شناسه، مشخصات و تاریخ ایجاد محصول نمی‌توانند خالی باشند");
        }
        if (initialStock < 0) {
            throw new IllegalArgumentException("موجودی اولیه نمی‌تواند منفی باشد");
        }
        this.id = id;
        this.details = details;
        this.stock = initialStock;
        this.active = true;
        this.salesCount = 0;
        this.ratingSum = 0;
        this.ratingCount = 0;
        this.createdAt = createdAt;
    }

    /**
     * REQUIRES: newDetails معتبر باشد.
     * MODIFIES: این محصول.
     * EFFECTS: مشخصات محصول به‌روزرسانی می‌شود؛ موجودی، وضعیت فعالیت و شناسه تغییر نمی‌کنند.
     */
    public void updateDetails(ProductDetails newDetails) {
        if (newDetails == null) {
            throw new IllegalArgumentException("مشخصات جدید محصول نمی‌تواند خالی باشد");
        }
        this.details = newDetails;
    }

    /**
     * MODIFIES: این محصول.
     * EFFECTS: محصول غیرفعال می‌شود و دیگر قابل خرید نیست؛ سفارش‌های پیشین تغییری نمی‌کنند.
     */
    public void deactivate() {
        this.active = false;
    }

    /**
     * REQUIRES: quantityChange نتیجه‌ای منفی در موجودی ایجاد نکند.
     * MODIFIES: این محصول.
     * EFFECTS: موجودی به اندازه quantityChange (مثبت یا منفی) تغییر می‌کند
     * و هرگز به کمتر از صفر نمی‌رسد.
     */
    public void changeStock(int quantityChange) {
        long newStock = (long) stock + quantityChange;
        if (newStock < 0 || newStock > Integer.MAX_VALUE) {
            throw new IllegalArgumentException(
                    "موجودی نمی‌تواند منفی شود؛ موجودی فعلی: " + stock);
        }
        this.stock = (int) newStock;
    }

    /**
     * REQUIRES: quantity مثبت و حداکثر برابر موجودی فعلی باشد.
     * MODIFIES: این محصول.
     * EFFECTS: موجودی به اندازه quantity کاهش می‌یابد و شمار فروش افزایش می‌یابد.
     */
    public void fulfillSale(Quantity quantity) {
        if (stock < quantity.value()) {
            throw new IllegalArgumentException("موجودی محصول برای این سفارش کافی نیست");
        }
        changeStock(-quantity.value());
        this.salesCount += quantity.value();
    }

    /**
     * MODIFIES: این محصول.
     * EFFECTS: امتیاز جدید در میانگین امتیاز محصول لحاظ می‌شود.
     */
    public void recordRating(Rating rating) {
        if (rating == null) {
            throw new IllegalArgumentException("امتیاز نمی‌تواند خالی باشد");
        }
        this.ratingSum += rating.stars();
        this.ratingCount++;
    }

    /**
     * EFFECTS: میانگین امتیاز محصول را برمی‌گرداند؛ برای محصول بدون امتیاز صفر است.
     */
    public double averageRating() {
        return ratingCount == 0 ? 0.0 : (double) ratingSum / ratingCount;
    }

    public boolean hasSufficientStock(Quantity quantity) {
        if (quantity == null) {
            throw new IllegalArgumentException("تعداد نمی‌تواند خالی باشد");
        }
        return stock >= quantity.value();
    }

    /**
     * EFFECTS: تنها زمانی true است که محصول فعال باشد و موجودی آن بیشتر از صفر باشد.
     */
    public boolean isPurchasable() {
        return active && stock > 0;
    }

    /** Returns a detached copy of the current catalog data and counters. */
    public Product snapshot() {
        Product copy = new Product(id, details, stock, createdAt);
        copy.active = active;
        copy.salesCount = salesCount;
        copy.ratingSum = ratingSum;
        copy.ratingCount = ratingCount;
        return copy;
    }

    public ProductId id() {
        return id;
    }

    public String name() {
        return details.name();
    }

    public String description() {
        return details.description();
    }

    public Money price() {
        return details.price();
    }

    public CategoryId categoryId() {
        return details.categoryId();
    }

    public String brand() {
        return details.brand();
    }

    public List<String> imageUrls() {
        return details.imageUrls();
    }

    public ProductDetails details() {
        return details;
    }

    public int stock() {
        return stock;
    }

    public boolean isActive() {
        return active;
    }

    public int salesCount() {
        return salesCount;
    }

    public LocalDateTime createdAt() {
        return createdAt;
    }
}
