package ir.ac.aut.shop.cli;

import ir.ac.aut.shop.model.Address;
import ir.ac.aut.shop.model.AddressDetails;
import ir.ac.aut.shop.model.AddressId;
import ir.ac.aut.shop.model.EmailAddress;
import ir.ac.aut.shop.model.MobileNumber;
import ir.ac.aut.shop.model.Password;
import ir.ac.aut.shop.model.User;
import ir.ac.aut.shop.model.UserId;
import ir.ac.aut.shop.service.UserService;
import ir.ac.aut.shop.service.exception.ShopException;

import java.util.List;

/**
 * منوی مشاهده و ویرایش پروفایل و مدیریت آدرس‌ها.
 */
public class ProfileMenu {

    private final ConsoleIo io;
    private final UserService userService;

    public ProfileMenu(ConsoleIo io, UserService userService) {
        this.io = io;
        this.userService = userService;
    }

    public void show(User user) {
        while (true) {
            io.printSeparator();
            io.printLine("=== پروفایل کاربری ===");
            io.printLine("1. مشاهده پروفایل");
            io.printLine("2. ویرایش پروفایل");
            io.printLine("3. مدیریت آدرس‌ها");
            io.printLine("4. تغییر رمز عبور");
            io.printLine("0. بازگشت");
            int choice = io.readInt("گزینه موردنظر را انتخاب کنید:");
            switch (choice) {
                case 1 -> viewProfile(user.id());
                case 2 -> editProfile(user.id());
                case 3 -> manageAddresses(user.id());
                case 4 -> changePassword(user.id());
                case 0 -> {
                    return;
                }
                default -> io.printError("گزینه انتخابی معتبر نیست.");
            }
        }
    }

    private void viewProfile(UserId userId) {
        try {
            User user = userService.viewProfile(userId);
            io.printSeparator();
            io.printLine("شناسه کاربری: " + user.id().value());
            io.printLine("نام کامل: " + user.fullName());
            io.printLine("ایمیل: " + (user.email() == null ? "ثبت نشده" : user.email().value()));
            io.printLine("شماره موبایل: "
                    + (user.mobile() == null ? "ثبت نشده" : user.mobile().value()));
            io.printLine("نقش: " + user.role().displayName());
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private void editProfile(UserId userId) {
        try {
            String fullName = io.readNonEmptyLine("نام کامل جدید:");
            String email = io.readLine("ایمیل جدید (اختیاری در صورت ثبت موبایل):");
            String mobile = io.readLine("شماره موبایل جدید (اختیاری در صورت ثبت ایمیل):");
            userService.updateProfile(userId,
                    email.isBlank() ? null : new EmailAddress(email),
                    mobile.isBlank() ? null : new MobileNumber(mobile),
                    fullName);
            io.printLine("پروفایل با موفقیت به‌روزرسانی شد.");
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private void changePassword(UserId userId) {
        try {
            String newPassword = io.readNonEmptyLine("رمز عبور جدید:");
            userService.changePassword(userId, Password.fromPlainText(newPassword));
            io.printLine("رمز عبور با موفقیت تغییر کرد.");
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private void manageAddresses(UserId userId) {
        while (true) {
            io.printSeparator();
            io.printLine("=== مدیریت آدرس‌ها ===");
            listAddresses(userId);
            io.printLine("1. افزودن آدرس");
            io.printLine("2. ویرایش آدرس");
            io.printLine("3. حذف آدرس");
            io.printLine("0. بازگشت");
            int choice = io.readInt("گزینه موردنظر را انتخاب کنید:");
            switch (choice) {
                case 1 -> addAddress(userId);
                case 2 -> editAddress(userId);
                case 3 -> removeAddress(userId);
                case 0 -> {
                    return;
                }
                default -> io.printError("گزینه انتخابی معتبر نیست.");
            }
        }
    }

    private void listAddresses(UserId userId) {
        try {
            List<Address> addresses = userService.viewProfile(userId).addresses();
            if (addresses.isEmpty()) {
                io.printLine("هنوز آدرسی ثبت نشده است.");
                return;
            }
            for (Address address : addresses) {
                io.printLine("[" + address.id().value() + "] " + address.title()
                        + (address.isDefaultAddress() ? " (پیش‌فرض)" : "")
                        + " - " + address.country() + "، " + address.city()
                        + "، " + address.streetAddress()
                        + " - گیرنده: " + address.recipientName()
                        + " - کد پستی: " + address.postalCode());
            }
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private void addAddress(UserId userId) {
        try {
            AddressDetails details = readAddressDetails();
            Address address = userService.addAddress(userId, details);
            io.printLine("آدرس با شناسه " + address.id().value() + " ثبت شد.");
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private void editAddress(UserId userId) {
        try {
            AddressId addressId = new AddressId(io.readNonEmptyLine("شناسه آدرس موردنظر:"));
            AddressDetails details = readAddressDetails();
            userService.updateAddress(userId, addressId, details);
            io.printLine("آدرس با موفقیت به‌روزرسانی شد.");
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private void removeAddress(UserId userId) {
        try {
            AddressId addressId = new AddressId(io.readNonEmptyLine("شناسه آدرس موردنظر:"));
            userService.removeAddress(userId, addressId);
            io.printLine("آدرس حذف شد.");
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private AddressDetails readAddressDetails() {
        String recipientName = io.readNonEmptyLine("نام گیرنده:");
        String phone = io.readNonEmptyLine("شماره تلفن گیرنده:");
        String country = io.readNonEmptyLine("کشور:");
        String city = io.readNonEmptyLine("شهر:");
        String streetAddress = io.readNonEmptyLine("آدرس:");
        String postalCode = io.readNonEmptyLine("کد پستی (۱۰ رقم):");
        String title = io.readNonEmptyLine("عنوان آدرس (نمونه: خانه):");
        boolean isDefault = io.confirm("آیا این آدرس پیش‌فرض باشد؟");
        return new AddressDetails(
                recipientName,
                new MobileNumber(phone),
                country,
                city,
                streetAddress,
                postalCode,
                title,
                isDefault);
    }
}
