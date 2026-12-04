package ir.ac.aut.shop.model;

import java.util.List;

/**
 * شیء مقداری تغییرناپذیر مشخصات محصول؛ هنگام ویرایش، نمونه جدید جایگزین نمونه قبلی می‌شود.
 */
public record ProductDetails(
        String name,
        String description,
        Money price,
        CategoryId categoryId,
        String brand,
        List<String> imageUrls) {

    public ProductDetails {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("نام محصول نمی‌تواند خالی باشد");
        }
        if (description == null) {
            description = "";
        }
        if (price == null) {
            throw new IllegalArgumentException("قیمت محصول نمی‌تواند خالی باشد");
        }
        if (categoryId == null) {
            throw new IllegalArgumentException("دسته‌بندی محصول الزامی است");
        }
        if (brand == null || brand.isBlank()) {
            throw new IllegalArgumentException("برند محصول نمی‌تواند خالی باشد");
        }
        imageUrls = imageUrls == null ? List.of() : List.copyOf(imageUrls);
    }
}
