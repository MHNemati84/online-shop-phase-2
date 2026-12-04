package ir.ac.aut.shop.model;

import java.util.Objects;

/**
 * شیء مقداری معیارهای فیلتر محصولات.
 * با متدهای with* به صورت تغییرناپذیر کامل می‌شود و با matches بررسی می‌شود.
 */
public final class ProductFilter {

    private final CategoryId categoryId;
    private final Money minPrice;
    private final Money maxPrice;
    private final String brand;
    private final Rating minRating;
    private final boolean inStockOnly;

    private ProductFilter(CategoryId categoryId, Money minPrice, Money maxPrice,
                          String brand, Rating minRating, boolean inStockOnly) {
        this.categoryId = categoryId;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.brand = brand;
        this.minRating = minRating;
        this.inStockOnly = inStockOnly;
    }

    public static ProductFilter unfiltered() {
        return new ProductFilter(null, null, null, null, null, false);
    }

    /**
     * REQUIRES: minPrice و maxPrice نامنفی باشند.
     * EFFECTS: فیلتر جدید با محدوده قیمت مشخص‌شده برمی‌گرداند؛ این فیلتر تغییر نمی‌کند.
     */
    public ProductFilter withPriceRange(Money minPrice, Money maxPrice) {
        if (minPrice != null && maxPrice != null && minPrice.isGreaterThan(maxPrice)) {
            throw new IllegalArgumentException("حداقل قیمت نمی‌تواند بیشتر از حداکثر قیمت باشد");
        }
        return new ProductFilter(categoryId, minPrice, maxPrice, brand, minRating, inStockOnly);
    }

    public ProductFilter withCategory(CategoryId categoryId) {
        return new ProductFilter(categoryId, minPrice, maxPrice, brand, minRating, inStockOnly);
    }

    public ProductFilter withBrand(String brand) {
        return new ProductFilter(categoryId, minPrice, maxPrice, brand, minRating, inStockOnly);
    }

    public ProductFilter withMinimumRating(Rating minRating) {
        return new ProductFilter(categoryId, minPrice, maxPrice, brand, minRating, inStockOnly);
    }

    public ProductFilter withInStockOnly() {
        return new ProductFilter(categoryId, minPrice, maxPrice, brand, minRating, true);
    }

    /**
     * REQUIRES: product غیر null و فعال باشد.
     * EFFECTS: اگر محصول با همه معیارها منطبق باشد true برمی‌گرداند؛ وضعیت را تغییر نمی‌دهد.
     */
    public boolean matches(Product product) {
        boolean categoryMatches = categoryId == null || product.categoryId().equals(categoryId);
        boolean minPriceMatches = minPrice == null || !product.price().isLessThan(minPrice);
        boolean maxPriceMatches = maxPrice == null || !product.price().isGreaterThan(maxPrice);
        boolean brandMatches = brand == null || brand.isBlank()
                || product.brand().equalsIgnoreCase(brand.trim());
        boolean ratingMatches = minRating == null || product.averageRating() >= minRating.stars();
        boolean stockMatches = !inStockOnly || product.stock() > 0;
        return categoryMatches && minPriceMatches && maxPriceMatches
                && brandMatches && ratingMatches && stockMatches;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ProductFilter that)) {
            return false;
        }
        return inStockOnly == that.inStockOnly
                && Objects.equals(categoryId, that.categoryId)
                && Objects.equals(minPrice, that.minPrice)
                && Objects.equals(maxPrice, that.maxPrice)
                && Objects.equals(brand, that.brand)
                && Objects.equals(minRating, that.minRating);
    }

    @Override
    public int hashCode() {
        return Objects.hash(categoryId, minPrice, maxPrice, brand, minRating, inStockOnly);
    }

    public CategoryId categoryId() {
        return categoryId;
    }

    public Money minPrice() {
        return minPrice;
    }

    public Money maxPrice() {
        return maxPrice;
    }

    public String brand() {
        return brand;
    }

    public Rating minRating() {
        return minRating;
    }

    public boolean isInStockOnly() {
        return inStockOnly;
    }
}
