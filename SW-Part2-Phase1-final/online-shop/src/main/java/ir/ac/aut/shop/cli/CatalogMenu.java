package ir.ac.aut.shop.cli;

import ir.ac.aut.shop.model.Category;
import ir.ac.aut.shop.model.CategoryId;
import ir.ac.aut.shop.model.Money;
import ir.ac.aut.shop.model.Product;
import ir.ac.aut.shop.model.ProductFilter;
import ir.ac.aut.shop.model.ProductId;
import ir.ac.aut.shop.model.Rating;
import ir.ac.aut.shop.model.SortOption;
import ir.ac.aut.shop.service.CategoryService;
import ir.ac.aut.shop.service.ProductService;
import ir.ac.aut.shop.service.ReviewService;
import ir.ac.aut.shop.service.exception.ShopException;

import java.util.List;

/**
 * منوی مشاهده محصولات، دسته‌بندی‌ها، جست‌وجو، فیلتر و مرتب‌سازی.
 */
public class CatalogMenu {

    private final ConsoleIo io;
    private final CategoryService categoryService;
    private final ProductService productService;
    private final ReviewService reviewService;

    public CatalogMenu(ConsoleIo io, CategoryService categoryService,
                       ProductService productService, ReviewService reviewService) {
        this.io = io;
        this.categoryService = categoryService;
        this.productService = productService;
        this.reviewService = reviewService;
    }

    public void show() {
        while (true) {
            io.printSeparator();
            io.printLine("=== محصولات و دسته‌بندی‌ها ===");
            io.printLine("1. مشاهده دسته‌بندی‌ها");
            io.printLine("2. مشاهده محصولات یک دسته‌بندی");
            io.printLine("3. جست‌وجوی محصول");
            io.printLine("4. فیلتر محصولات");
            io.printLine("5. مرتب‌سازی محصولات");
            io.printLine("6. مشاهده جزئیات محصول");
            io.printLine("0. بازگشت");
            int choice = io.readInt("گزینه موردنظر را انتخاب کنید:");
            switch (choice) {
                case 1 -> listCategories();
                case 2 -> listProductsByCategory();
                case 3 -> searchProducts();
                case 4 -> filterProducts();
                case 5 -> sortProducts();
                case 6 -> viewProductDetails();
                case 0 -> {
                    return;
                }
                default -> io.printError("گزینه انتخابی معتبر نیست.");
            }
        }
    }

    private void listCategories() {
        List<Category> categories = categoryService.listActiveCategories();
        if (categories.isEmpty()) {
            io.printLine("در حال حاضر دسته‌بندی فعالی وجود ندارد.");
            return;
        }
        io.printLine("دسته‌بندی‌های فعال:");
        for (Category category : categories) {
            io.printLine("[" + category.id().value() + "] " + category.name());
        }
    }

    private void listProductsByCategory() {
        try {
            CategoryId categoryId = new CategoryId(io.readNonEmptyLine("شناسه دسته‌بندی:"));
            List<Product> products = productService.listActiveProductsByCategory(categoryId);
            if (products.isEmpty()) {
                io.printLine("در این دسته‌بندی محصولی وجود ندارد.");
                return;
            }
            printProductTable(products);
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private void searchProducts() {
        try {
            String phrase = io.readNonEmptyLine("عبارت جست‌وجو (حداکثر ۱۰۰ کاراکتر):");
            List<Product> results = productService.searchProducts(phrase);
            if (results.isEmpty()) {
                io.printLine("محصولی مطابق با عبارت جست‌وجو یافت نشد.");
                return;
            }
            printProductTable(results);
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private void filterProducts() {
        try {
            ProductFilter filter = ProductFilter.unfiltered();
            io.printLine("معیارهای فیلتر (در صورت عدم تمایل، خالی بگذارید):");
            String categoryIdText = io.readLine("شناسه دسته‌بندی:");
            if (!categoryIdText.isBlank()) {
                CategoryId categoryId = new CategoryId(categoryIdText);
                categoryService.findCategory(categoryId);
                filter = filter.withCategory(categoryId);
            }
            String minPriceText = io.readLine("حداقل قیمت:");
            String maxPriceText = io.readLine("حداکثر قیمت:");
            Money minPrice = minPriceText.isBlank() ? null : Money.of(minPriceText);
            Money maxPrice = maxPriceText.isBlank() ? null : Money.of(maxPriceText);
            filter = filter.withPriceRange(minPrice, maxPrice);
            String brand = io.readLine("برند:");
            if (!brand.isBlank()) {
                filter = filter.withBrand(brand);
            }
            String ratingText = io.readLine("حداقل امتیاز (۱ تا ۵):");
            if (!ratingText.isBlank()) {
                filter = filter.withMinimumRating(new Rating(Integer.parseInt(ratingText)));
            }
            if (io.confirm("فقط محصولات موجود نمایش داده شوند؟")) {
                filter = filter.withInStockOnly();
            }
            List<Product> results = productService.filterProducts(filter);
            if (results.isEmpty()) {
                io.printLine("محصولی با این معیارها یافت نشد.");
                return;
            }
            printProductTable(results);
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private void sortProducts() {
        try {
            SortOption sortOption = readSortOption();
            List<Product> products = productService.sortProducts(
                    productService.listActiveProducts(), sortOption);
            printProductTable(products);
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private SortOption readSortOption() {
        SortOption[] options = SortOption.values();
        io.printLine("گزینه‌های مرتب‌سازی:");
        for (int index = 0; index < options.length; index++) {
            io.printLine((index + 1) + ". " + options[index].displayName());
        }
        int choice = io.readInt("گزینه موردنظر را انتخاب کنید:");
        if (choice < 1 || choice > options.length) {
            throw new IllegalArgumentException("گزینه مرتب‌سازی معتبر نیست");
        }
        return options[choice - 1];
    }

    private void viewProductDetails() {
        try {
            ProductId productId = new ProductId(io.readNonEmptyLine("شناسه محصول:"));
            Product product = productService.findProduct(productId);
            io.printSeparator();
            io.printLine("نام: " + product.name());
            io.printLine("برند: " + product.brand());
            io.printLine("دسته‌بندی: " + categoryService.findCategory(product.categoryId()).name());
            io.printLine("قیمت: " + product.price().amount());
            io.printLine("موجودی: " + product.stock());
            io.printLine("وضعیت: " + (product.isActive() ? "فعال" : "غیرفعال"));
            io.printLine("توضیحات: " + product.description());
            io.printLine("تصاویر: " + (product.imageUrls().isEmpty()
                    ? "-" : String.join(" | ", product.imageUrls())));
            io.printLine(String.format("امتیاز: %.1f از ۵", product.averageRating()));
            printProductReviews(productId);
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private void printProductReviews(ProductId productId) {
        var reviews = reviewService.reviewsOf(productId);
        if (reviews.isEmpty()) {
            io.printLine("نظرات کاربران: هنوز نظری ثبت نشده است.");
            return;
        }
        io.printLine("نظرات کاربران:");
        for (var review : reviews) {
            io.printLine("- " + reviewService.maskedDisplayName(review.authorId())
                    + (review.rating() == null ? " (بدون امتیاز): "
                            : " (امتیاز " + review.rating().stars() + " از ۵): ")
                    + review.commentText());
        }
    }

    private void printProductTable(List<Product> products) {
        io.printLine(String.format("%-8s %-28s %-12s %-10s %-8s %-8s",
                "شناسه", "نام", "برند", "قیمت", "موجودی", "امتیاز"));
        for (Product product : products) {
            io.printLine(String.format("%-8s %-28s %-12s %-10s %-8d %-8s",
                    product.id().value(),
                    shorten(product.name(), 26),
                    shorten(product.brand(), 11),
                    product.price().amount(),
                    product.stock(),
                    String.format("%.1f", product.averageRating())));
        }
    }

    private String shorten(String text, int maxLength) {
        return text.length() <= maxLength ? text : text.substring(0, maxLength - 1) + "…";
    }
}
