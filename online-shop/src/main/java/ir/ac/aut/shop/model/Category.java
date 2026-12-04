package ir.ac.aut.shop.model;

/**
 * موجودیت دسته‌بندی محصول.
 */
public class Category {

    private final CategoryId id;
    private String name;
    private boolean active;

    public Category(CategoryId id, String name) {
        if (id == null) {
            throw new IllegalArgumentException("شناسه دسته‌بندی نمی‌تواند خالی باشد");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("نام دسته‌بندی نمی‌تواند خالی باشد");
        }
        this.id = id;
        this.name = name;
        this.active = true;
    }

    public void rename(String newName) {
        if (newName == null || newName.isBlank()) {
            throw new IllegalArgumentException("نام دسته‌بندی نمی‌تواند خالی باشد");
        }
        this.name = newName;
    }

    /** Returns a detached copy of the category. */
    public Category snapshot() {
        Category copy = new Category(id, name);
        copy.active = active;
        return copy;
    }

    public CategoryId id() {
        return id;
    }

    public String name() {
        return name;
    }

    public boolean isActive() {
        return active;
    }
}
