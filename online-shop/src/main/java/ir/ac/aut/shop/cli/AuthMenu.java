package ir.ac.aut.shop.cli;

import ir.ac.aut.shop.model.EmailAddress;
import ir.ac.aut.shop.model.MobileNumber;
import ir.ac.aut.shop.model.Password;
import ir.ac.aut.shop.model.User;
import ir.ac.aut.shop.model.UserRole;
import ir.ac.aut.shop.service.AuthService;
import ir.ac.aut.shop.service.UserService;
import ir.ac.aut.shop.service.exception.ShopException;

/**
 * منوی ورود، ثبت‌نام و بازیابی رمز عبور برای کاربر مهمان.
 */
public class AuthMenu {

    private final ConsoleIo io;
    private final AuthService authService;
    private final UserService userService;

    public AuthMenu(ConsoleIo io, AuthService authService, UserService userService) {
        this.io = io;
        this.authService = authService;
        this.userService = userService;
    }

    /**
     * EFFECTS: کاربر مهمان را در صورت موفقیت وارد حساب می‌کند و کاربر واردشده را برمی‌گرداند.
     */
    public User showGuestMenu() {
        while (true) {
            io.printSeparator();
            io.printLine("=== فروشگاه آنلاین - ورود به حساب ===");
            io.printLine("1. ثبت‌نام");
            io.printLine("2. ورود");
            io.printLine("3. فراموشی رمز عبور");
            io.printLine("0. خروج از برنامه");
            int choice = io.readInt("گزینه موردنظر را انتخاب کنید:");
            switch (choice) {
                case 1 -> register();
                case 2 -> {
                    User user = login();
                    if (user != null) {
                        return user;
                    }
                }
                case 3 -> resetPassword();
                case 0 -> {
                    io.printLine("از بازدید شما سپاسگزاریم. خداحافظ!");
                    return null;
                }
                default -> io.printError("گزینه انتخابی معتبر نیست.");
            }
        }
    }

    private void register() {
        try {
            String email = io.readLine("ایمیل (اختیاری اگر موبایل دارید):");
            String mobile = io.readLine("شماره موبایل (اختیاری اگر ایمیل دارید):");
            String password = io.readNonEmptyLine("رمز عبور:");
            String fullName = io.readNonEmptyLine("نام کامل:");
            User user = userService.register(
                    email.isBlank() ? null : new EmailAddress(email),
                    mobile.isBlank() ? null : new MobileNumber(mobile),
                    Password.fromPlainText(password),
                    fullName,
                    UserRole.CUSTOMER);
            io.printLine("ثبت‌نام با موفقیت انجام شد؛ شناسه کاربری شما: " + user.id().value());
            io.printLine("کد بازیابی محرمانه (فقط اکنون نمایش داده می‌شود؛ آن را نگه دارید): "
                    + authService.createRecoveryCode(user.id(), password));
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private User login() {
        try {
            String identifier = io.readNonEmptyLine("ایمیل یا شماره موبایل:");
            String password = io.readNonEmptyLine("رمز عبور:");
            User user = authService.login(identifier, password);
            io.printLine("ورود موفق. خوش آمدید " + user.fullName() + "!");
            return user;
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError("ایمیل/شماره موبایل یا رمز عبور صحیح نیست.");
            return null;
        }
    }

    private void resetPassword() {
        try {
            String identifier = io.readNonEmptyLine("ایمیل یا شماره موبایل ثبت‌شده:");
            String recoveryCode = io.readNonEmptyLine(
                    "کد بازیابی محرمانه دریافت‌شده هنگام ثبت‌نام:");
            String newPassword = io.readNonEmptyLine("رمز عبور جدید:");
            authService.resetPassword(identifier, recoveryCode, newPassword);
            io.printLine("رمز عبور با موفقیت بازیابی شد؛ اکنون می‌توانید وارد شوید.");
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }
}
