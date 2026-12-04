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

import java.util.NoSuchElementException;

/**
 * نقطه ورود و راه‌اندازی برنامه؛ لایه‌ها را به هم متصل می‌کند،
 * داده‌های نمونه را بارگذاری و رابط خط فرمان را اجرا می‌کند.
 */
public class OnlineShopApplication {

    /** Starts the interactive application with in-memory demo data. */
    public static void main(String[] args) {
        ConsoleIo consoleIo = new ConsoleIo();

        UserService userService = DemoData.createUsers();
        AuthService authService = new AuthService(userService);
        CategoryService categoryService = new CategoryService(authService);
        ProductService productService = new ProductService(categoryService, authService);
        CartService cartService = new CartService(productService, authService);
        PaymentGateway paymentGateway = new SimulatedPaymentGateway(
                () -> consoleIo.confirm("درگاه پرداخت (شبیه‌سازی‌شده): آیا پرداخت تأیید می‌شود؟"));
        OrderService orderService = new OrderService(userService, cartService, productService, authService);
        PaymentService paymentService = new PaymentService(orderService, paymentGateway);
        ReviewService reviewService = new ReviewService(userService, productService, orderService);
        InventoryService inventoryService = new InventoryService(productService, authService);

        DemoData.seed(authService, categoryService, productService);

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

}
