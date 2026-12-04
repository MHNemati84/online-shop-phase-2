package ir.ac.aut.shop;

import ir.ac.aut.shop.cli.AdminMenu;
import ir.ac.aut.shop.cli.AuthMenu;
import ir.ac.aut.shop.cli.CartMenu;
import ir.ac.aut.shop.cli.CatalogMenu;
import ir.ac.aut.shop.cli.CheckoutMenu;
import ir.ac.aut.shop.cli.ConsoleIo;
import ir.ac.aut.shop.cli.OnlineShopCli;
import ir.ac.aut.shop.cli.OrdersMenu;
import ir.ac.aut.shop.cli.ProfileMenu;
import ir.ac.aut.shop.cli.ReviewMenu;
import ir.ac.aut.shop.model.Category;
import ir.ac.aut.shop.model.CategoryId;
import ir.ac.aut.shop.model.EmailAddress;
import ir.ac.aut.shop.model.Money;
import ir.ac.aut.shop.model.MobileNumber;
import ir.ac.aut.shop.model.Password;
import ir.ac.aut.shop.model.ProductDetails;
import ir.ac.aut.shop.service.AuthService;
import ir.ac.aut.shop.service.CartService;
import ir.ac.aut.shop.service.CategoryService;
import ir.ac.aut.shop.service.InventoryService;
import ir.ac.aut.shop.service.OrderService;
import ir.ac.aut.shop.service.PaymentGateway;
import ir.ac.aut.shop.service.PaymentService;
import ir.ac.aut.shop.service.ProductService;
import ir.ac.aut.shop.service.ReviewService;
import ir.ac.aut.shop.service.SimulatedPaymentGateway;
import ir.ac.aut.shop.service.UserService;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * نقطه ورود و راه‌اندازی برنامه؛ لایه‌ها را به هم متصل می‌کند،
 * داده‌های نمونه را بارگذاری و رابط خط فرمان را اجرا می‌کند.
 */
public class OnlineShopApplication {

    private static final String DEMO_ADMIN_EMAIL = "admin@shop.ir";
    private static final String DEMO_ADMIN_PASSWORD = "admin123";

    /** Starts the interactive application with in-memory demo data. */
    public static void main(String[] args) {
        ConsoleIo consoleIo = new ConsoleIo();

        UserService userService = new UserService(
                new EmailAddress(DEMO_ADMIN_EMAIL),
                new MobileNumber("09120000000"),
                Password.fromPlainText(DEMO_ADMIN_PASSWORD),
                "مدیر فروشگاه");
        AuthService authService = new AuthService(userService);
        CategoryService categoryService = new CategoryService(authService);
        ProductService productService = new ProductService(categoryService, authService);
        CartService cartService = new CartService(productService, authService);
        PaymentGateway paymentGateway = new SimulatedPaymentGateway(
                () -> consoleIo.confirm("درگاه پرداخت (شبیه‌سازی‌شده): آیا پرداخت تأیید می‌شود؟"));
        OrderService orderService = new OrderService(
                userService, cartService, productService, authService, paymentGateway);
        PaymentService paymentService = orderService.paymentService();
        ReviewService reviewService = new ReviewService(userService, productService, orderService);
        InventoryService inventoryService = new InventoryService(productService, authService);

        authService.login(DEMO_ADMIN_EMAIL, DEMO_ADMIN_PASSWORD);
        try {
            seedSampleData(categoryService, productService);
        } finally {
            authService.logout();
        }

        OnlineShopCli onlineShopCli = new OnlineShopCli(
                consoleIo,
                authService,
                new AuthMenu(consoleIo, authService, userService),
                new ProfileMenu(consoleIo, userService),
                new CatalogMenu(consoleIo, categoryService, productService, reviewService),
                new CartMenu(consoleIo, cartService),
                new CheckoutMenu(consoleIo, userService, orderService, paymentService),
                new OrdersMenu(consoleIo, orderService),
                new ReviewMenu(consoleIo, productService, reviewService),
                new AdminMenu(consoleIo, authService, categoryService, productService, orderService,
                        inventoryService));
        try {
            onlineShopCli.run();
        } catch (NoSuchElementException endOfInput) {
            authService.logout();
            consoleIo.printLine("ورودی پایان یافت؛ برنامه بسته شد.");
        }
    }

    /**
     * EFFECTS: دسته‌بندی‌ها و محصولات نمونه را با نشست مدیر ایجاد می‌کند.
     */
    private static void seedSampleData(CategoryService categoryService,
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
