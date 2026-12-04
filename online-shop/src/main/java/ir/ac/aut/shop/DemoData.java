package ir.ac.aut.shop;

import ir.ac.aut.shop.model.Category;
import ir.ac.aut.shop.model.CategoryId;
import ir.ac.aut.shop.model.EmailAddress;
import ir.ac.aut.shop.model.Money;
import ir.ac.aut.shop.model.MobileNumber;
import ir.ac.aut.shop.model.Password;
import ir.ac.aut.shop.model.ProductDetails;
import ir.ac.aut.shop.service.AuthService;
import ir.ac.aut.shop.service.CategoryService;
import ir.ac.aut.shop.service.ProductService;
import ir.ac.aut.shop.service.UserService;
import java.util.List;

/** Creates the demo account and populates the in-memory catalog at startup. */
final class DemoData {

    private static final String DEMO_ADMIN_EMAIL = "admin@shop.ir";
    private static final String DEMO_ADMIN_PASSWORD = "admin123";

    private DemoData() {
    }

    static UserService createUsers() {
        return new UserService(new EmailAddress(DEMO_ADMIN_EMAIL),
                new MobileNumber("09120000000"),
                Password.fromPlainText(DEMO_ADMIN_PASSWORD), "مدیر فروشگاه");
    }

    static void seed(AuthService auth, CategoryService categories, ProductService products) {
        auth.login(DEMO_ADMIN_EMAIL, DEMO_ADMIN_PASSWORD);
        try {
            seedCatalog(categories, products);
        } finally {
            auth.logout();
        }
    }

    /**
     * EFFECTS: دسته‌بندی‌ها و محصولات نمونه را با نشست مدیر ایجاد می‌کند.
     */
    private static void seedCatalog(CategoryService categoryService,
                                       ProductService productService) {
        Category laptops = categoryService.createCategory("لپ‌تاپ");
        Category phones = categoryService.createCategory("موبایل");
        Category headphones = categoryService.createCategory("هدفون");

        createSampleProduct(productService, "لپ‌تاپ لنوو ThinkPad", "لپ‌تاپ تجاری ۱۴ اینچ",
                "24500000", laptops.id().value(), "Lenovo", 5);
        createSampleProduct(productService, "لپ‌تاپ ایسوس VivoBook", "لپ‌تاپ خانگی ۱۵ اینچ",
                "18900000", laptops.id().value(), "Asus", 7);
        createSampleProduct(productService, "گوشی سامسونگ Galaxy A55", "گوشی میان‌رده ۵G",
                "21500000", phones.id().value(), "Samsung", 12);
        createSampleProduct(productService, "گوشی شیائومی Redmi Note 13", "گوشی اقتصادی",
                "11250000", phones.id().value(), "Xiaomi", 20);
        createSampleProduct(productService, "هدفون سونی WH-1000", "هدفون بی‌سیم نویزگیر",
                "9800000", headphones.id().value(), "Sony", 9);
    }

    private static void createSampleProduct(ProductService productService, String name,
                                            String description, String price,
                                            String categoryId, String brand, int stock) {
        productService.createProduct(
                new ProductDetails(name, description, Money.of(price),
                        new CategoryId(categoryId), brand,
                        List.of()),
                stock);
    }
}
