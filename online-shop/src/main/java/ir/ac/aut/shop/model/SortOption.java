package ir.ac.aut.shop.model;

import java.util.Comparator;

/**
 * گزینه‌های مجاز مرتب‌سازی محصولات؛ تنها همین مقادیر از سوی کاربر قابل انتخاب است.
 */
public enum SortOption {
    CHEAPEST("ارزان‌ترین", Comparator.comparing(Product::price)),
    MOST_EXPENSIVE("گران‌ترین", Comparator.comparing(Product::price).reversed()),
    NEWEST("جدیدترین", Comparator.comparing(Product::createdAt).reversed()),
    MOST_POPULAR("محبوب‌ترین", Comparator.comparingInt(Product::salesCount).reversed()),
    HIGHEST_RATED("بیشترین امتیاز", Comparator.comparingDouble(Product::averageRating).reversed());

    private final String displayName;

    private final Comparator<Product> comparator;

    SortOption(String displayName, Comparator<Product> comparator) {
        this.displayName = displayName;
        this.comparator = comparator;
    }

    public Comparator<Product> comparator() {
        return comparator;
    }

    public String displayName() {
        return displayName;
    }
}
