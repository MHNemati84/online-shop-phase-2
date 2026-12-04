package ir.ac.aut.shop.cli;

import ir.ac.aut.shop.model.User;
import ir.ac.aut.shop.model.UserRole;
import ir.ac.aut.shop.service.AuthService;

/**
 * منوی اصلی برنامه؛ مسیر نمایش گزینه‌ها را بر اساس وضعیت ورود و نقش کاربر تعیین می‌کند.
 */
public class OnlineShopCli {

    private final ConsoleIo io;
    private final AuthService authService;
    private final AuthMenu authMenu;
    private final ProfileMenu profileMenu;
    private final CatalogMenu catalogMenu;
    private final CartMenu cartMenu;
    private final CheckoutMenu checkoutMenu;
    private final OrdersMenu ordersMenu;
    private final ReviewMenu reviewMenu;
    private final AdminMenu adminMenu;

    public OnlineShopCli(ConsoleIo io, AuthService authService, AuthMenu authMenu,
                         ProfileMenu profileMenu, CatalogMenu catalogMenu, CartMenu cartMenu,
                         CheckoutMenu checkoutMenu, OrdersMenu ordersMenu, ReviewMenu reviewMenu,
                         AdminMenu adminMenu) {
        this.io = io;
        this.authService = authService;
        this.authMenu = authMenu;
        this.profileMenu = profileMenu;
        this.catalogMenu = catalogMenu;
        this.cartMenu = cartMenu;
        this.checkoutMenu = checkoutMenu;
        this.ordersMenu = ordersMenu;
        this.reviewMenu = reviewMenu;
        this.adminMenu = adminMenu;
    }

    /**
     * EFFECTS: حلقه اصلی برنامه تا زمان خروج کاربر اجرا می‌شود؛
     * پس از خروج از حساب، دسترسی به بخش‌های مخصوص کاربران قطع می‌شود.
     */
    public void run() {
        io.printLine("به فروشگاه آنلاین خوش آمدید!");
        User user = authMenu.showGuestMenu();
        while (user != null) {
            user = showMemberMenu(user);
        }
    }

    private User showMemberMenu(User user) {
        while (true) {
            io.printSeparator();
            io.printLine("=== فروشگاه آنلاین - " + user.fullName()
                    + " (" + user.role().displayName() + ") ===");
            io.printLine("1. محصولات و دسته‌بندی‌ها");
            io.printLine("2. سبد خرید");
            io.printLine("3. ثبت سفارش و پرداخت");
            io.printLine("4. سفارش‌های من");
            io.printLine("5. نظرات و امتیازدهی");
            io.printLine("6. پروفایل کاربری");
            if (user.role() == UserRole.ADMIN) {
                io.printLine("7. پنل مدیریت");
            }
            io.printLine("8. خروج از حساب کاربری");
            io.printLine("0. خروج از برنامه");
            int choice = io.readInt("گزینه موردنظر را انتخاب کنید:");
            switch (choice) {
                case 1 -> catalogMenu.show();
                case 2 -> cartMenu.show(user.id());
                case 3 -> checkoutMenu.show(user);
                case 4 -> ordersMenu.show(user);
                case 5 -> reviewMenu.show(user);
                case 6 -> profileMenu.show(user);
                case 7 -> {
                    if (user.role() == UserRole.ADMIN) {
                        adminMenu.show();
                    } else {
                        io.printError("گزینه انتخابی معتبر نیست.");
                    }
                }
                case 8 -> {
                    authService.logout();
                    io.printLine("از حساب خود خارج شدید.");
                    return authMenu.showGuestMenu();
                }
                case 0 -> {
                    io.printLine("از بازدید شما سپاسگزاریم. خداحافظ!");
                    return null;
                }
                default -> io.printError("گزینه انتخابی معتبر نیست.");
            }
        }
    }
}
