package ir.ac.aut.shop.service;

import ir.ac.aut.shop.model.CategoryId;
import ir.ac.aut.shop.model.Product;
import ir.ac.aut.shop.model.ProductDetails;
import ir.ac.aut.shop.model.ProductFilter;
import ir.ac.aut.shop.model.ProductId;
import ir.ac.aut.shop.model.SortOption;
import ir.ac.aut.shop.service.exception.ProductNotFoundException;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * سرویس مدیریت و جست‌وجوی محصولات؛ ذخیره‌سازی درون‌حافظه‌ای.
 */
public class ProductService {

    private static final int MAX_SEARCH_LENGTH = 100;

    private final CategoryService categoryService;
    private final AuthService authService;
    private final Map<ProductId, Product> productsById = new HashMap<>();
    private long nextProductIdValue = 1;

    public ProductService(CategoryService categoryService, AuthService authService) {
        this.categoryService = categoryService;
        this.authService = authService;
    }

    /**
     * REQUIRES: مشخصات معتبر، موجودی اولیه نامنفی و دسته‌بندی موجود باشد.
     * EFFECTS: محصول جدیدی فعال ایجاد و برگردانده می‌شود.
     */
    public Product createProduct(ProductDetails details, int initialStock) {
        authService.requireAdmin();
        if (initialStock < 0) {
            throw new IllegalArgumentException("موجودی اولیه نمی‌تواند منفی باشد");
        }
        if (details == null) {
            throw new IllegalArgumentException("مشخصات محصول نمی‌تواند خالی باشد");
        }
        categoryService.findCategory(details.categoryId());
        Product product = new Product(
                new ProductId("P-" + nextProductIdValue++),
                details,
                initialStock,
                LocalDateTime.now());
        productsById.put(product.id(), product);
        return product.snapshot();
    }

    /**
     * REQUIRES: محصول موجود و مشخصات جدید معتبر باشد.
     * MODIFIES: محصول.
     * EFFECTS: مشخصات محصول به‌روزرسانی می‌شود؛ موجودی و وضعیت فعالیت تغییر نمی‌کنند.
     */
    public void updateProduct(ProductId productId, ProductDetails newDetails) {
        authService.requireAdmin();
        if (newDetails == null) {
            throw new IllegalArgumentException("مشخصات جدید محصول نمی‌تواند خالی باشد");
        }
        categoryService.findCategory(newDetails.categoryId());
        findStoredProduct(productId).updateDetails(newDetails);
    }

    /**
     * MODIFIES: محصول.
     * EFFECTS: محصول غیرفعال می‌شود؛ اطلاعات سفارش‌های پیشین تغییر نمی‌کند.
     */
    public void deactivateProduct(ProductId productId) {
        authService.requireAdmin();
        findStoredProduct(productId).deactivate();
    }

    /** Returns a detached product and rejects an unknown product ID. */
    public Product findProduct(ProductId productId) {
        return findStoredProduct(productId).snapshot();
    }

    Product findStoredProduct(ProductId productId) {
        Product product = productsById.get(productId);
        if (product == null) {
            throw new ProductNotFoundException("محصول موردنظر یافت نشد");
        }
        return product;
    }

    /**
     * EFFECTS: فهرست محصولات فعال، مرتب‌شده از جدیدترین به قدیمی‌ترین.
     */
    public List<Product> listActiveProducts() {
        return productsById.values().stream()
                .filter(Product::isActive)
                .sorted(Comparator.comparing(Product::createdAt).reversed())
                .map(Product::snapshot)
                .toList();
    }

    /**
     * REQUIRES: دسته‌بندی موجود باشد.
     * EFFECTS: محصولات فعال آن دسته‌بندی را برمی‌گرداند.
     */
    public List<Product> listActiveProductsByCategory(CategoryId categoryId) {
        categoryService.findCategory(categoryId);
        return listActiveProducts().stream()
                .filter(product -> product.categoryId().equals(categoryId))
                .toList();
    }

    /**
     * REQUIRES: عبارت جست‌وجو حداکثر ۱۰۰ کاراکتر باشد.
     * EFFECTS: محصولات فعالی که نام یا توضیحات آن‌ها عبارت داده‌شده را دارد؛
     * در نبود نتیجه فهرستی خالی برگردانده می‌شود.
     */
    public List<Product> searchProducts(String searchPhrase) {
        if (searchPhrase == null || searchPhrase.isBlank()) {
            throw new IllegalArgumentException("عبارت جست‌وجو نمی‌تواند خالی باشد");
        }
        if (searchPhrase.length() > MAX_SEARCH_LENGTH) {
            throw new IllegalArgumentException("عبارت جست‌وجو نمی‌تواند بیش از ۱۰۰ کاراکتر باشد");
        }
        String phrase = searchPhrase.trim().toLowerCase(Locale.ROOT);
        return listActiveProducts().stream()
                .filter(product -> product.name().toLowerCase(Locale.ROOT).contains(phrase)
                        || product.description().toLowerCase(Locale.ROOT).contains(phrase))
                .toList();
    }

    /**
     * EFFECTS: محصولات فعالِ منطبق بر معیارهای فیلتر را برمی‌گرداند.
     */
    public List<Product> filterProducts(ProductFilter filter) {
        if (filter == null) {
            throw new IllegalArgumentException("فیلتر محصول نمی‌تواند خالی باشد");
        }
        if (filter.categoryId() != null) {
            categoryService.findCategory(filter.categoryId());
        }
        return listActiveProducts().stream()
                .filter(filter::matches)
                .toList();
    }

    /**
     * EFFECTS: فهرست مرتب‌شده محصولات را بر اساس گزینه انتخابی برمی‌گرداند؛
     * تنها گزینه‌های تعریف‌شده در SortOption پذیرفته می‌شوند.
     */
    public List<Product> sortProducts(List<Product> products, SortOption sortOption) {
        Comparator<Product> comparator = switch (sortOption) {
            case CHEAPEST -> Comparator.comparing(Product::price);
            case MOST_EXPENSIVE -> Comparator.comparing(Product::price).reversed();
            case NEWEST -> Comparator.comparing(Product::createdAt).reversed();
            case MOST_POPULAR -> Comparator.comparingInt(Product::salesCount).reversed();
            case HIGHEST_RATED -> Comparator.comparingDouble(Product::averageRating).reversed();
        };
        return products.stream()
                .sorted(comparator)
                .toList();
    }
}
