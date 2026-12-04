package ir.ac.aut.shop.model;

/**
 * گزینه‌های مجاز مرتب‌سازی محصولات؛ تنها همین مقادیر از سوی کاربر قابل انتخاب است.
 */
public enum SortOption {
    CHEAPEST("ارزان‌ترین"),
    MOST_EXPENSIVE("گران‌ترین"),
    NEWEST("جدیدترین"),
    MOST_POPULAR("محبوب‌ترین"),
    HIGHEST_RATED("بیشترین امتیاز");

    private final String displayName;

    SortOption(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
