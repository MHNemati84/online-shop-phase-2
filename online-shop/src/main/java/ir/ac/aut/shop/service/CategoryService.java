package ir.ac.aut.shop.service;

import ir.ac.aut.shop.model.Category;
import ir.ac.aut.shop.model.CategoryId;
import ir.ac.aut.shop.service.exception.CategoryNotFoundException;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * سرویس مدیریت دسته‌بندی‌ها؛ ذخیره‌سازی درون‌حافظه‌ای.
 */
public class CategoryService {

    private final AuthService authService;
    private final Map<CategoryId, Category> categoriesById = new HashMap<>();
    private long nextCategoryIdValue = 1;

    public CategoryService(AuthService authService) {
        this.authService = authService;
    }

    /**
     * REQUIRES: نام دسته‌بندی خالی نباشد.
     * EFFECTS: دسته‌بندی جدیدی فعال ایجاد و برگردانده می‌شود.
     */
    public Category createCategory(String name) {
        authService.requireAdmin();
        Category category = new Category(new CategoryId("C-" + nextCategoryIdValue++), name);
        categoriesById.put(category.id(), category);
        return category.snapshot();
    }

    /**
     * EFFECTS: فهرست دسته‌بندی‌های فعال، مرتب‌شده بر اساس نام.
     */
    public List<Category> listActiveCategories() {
        return categoriesById.values().stream()
                .filter(Category::isActive)
                .sorted(Comparator.comparing(Category::name))
                .map(Category::snapshot)
                .toList();
    }

    public Category findCategory(CategoryId categoryId) {
        Category category = categoriesById.get(categoryId);
        if (category == null) {
            throw new CategoryNotFoundException("دسته‌بندی یافت نشد");
        }
        return category.snapshot();
    }
}
