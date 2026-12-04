package ir.ac.aut.shop.service;

import ir.ac.aut.shop.model.Address;
import ir.ac.aut.shop.model.AddressDetails;
import ir.ac.aut.shop.model.AddressId;
import ir.ac.aut.shop.model.EmailAddress;
import ir.ac.aut.shop.model.MobileNumber;
import ir.ac.aut.shop.model.Password;
import ir.ac.aut.shop.model.User;
import ir.ac.aut.shop.model.UserId;
import ir.ac.aut.shop.model.UserRole;
import ir.ac.aut.shop.service.exception.AccountNotFoundException;
import ir.ac.aut.shop.service.exception.AddressNotFoundException;
import ir.ac.aut.shop.service.exception.DuplicateAccountException;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * سرویس مدیریت حساب‌های کاربری و پروفایل؛ ذخیره‌سازی درون‌حافظه‌ای.
 */
public class UserService {

    private final Map<UserId, User> usersById = new HashMap<>();
    private final Map<String, UserId> userIdsByIdentifier = new HashMap<>();
    private long nextUserIdValue = 1;
    private long nextAddressIdValue = 1;
    private UserId currentUserId;

    /** Creates an empty user registry without a bootstrap administrator. */
    public UserService() {
    }

    /** Creates the registry with its initial administrator at application startup. */
    public UserService(EmailAddress email, MobileNumber mobile,
                       Password password, String fullName) {
        registerAccount(email, mobile, password, fullName, UserRole.ADMIN);
    }

    /**
     * REQUIRES: ورودی‌ها معتبر و ایمیل یا موبایل تکراری نباشد.
     * EFFECTS: حساب کاربری جدید ایجاد و برگردانده می‌شود؛ رمز عبور رمزنگاری‌شده ذخیره می‌شود.
     */
    public User register(EmailAddress email, MobileNumber mobile,
                         Password password, String fullName, UserRole role) {
        if (role != UserRole.CUSTOMER) {
            throw new IllegalArgumentException("ثبت‌نام عمومی فقط برای مشتری مجاز است");
        }
        return registerAccount(email, mobile, password, fullName, role).profileSnapshot();
    }

    private User registerAccount(EmailAddress email, MobileNumber mobile,
                                 Password password, String fullName, UserRole role) {
        if (password == null || fullName == null || fullName.isBlank() || role == null) {
            throw new IllegalArgumentException("اطلاعات ثبت‌نام کامل نیست");
        }
        if (email == null && mobile == null) {
            throw new IllegalArgumentException("حداقل یکی از ایمیل یا شماره موبایل الزامی است");
        }
        if (email != null) {
            ensureIdentifierIsNew(email.value());
        }
        if (mobile != null) {
            ensureIdentifierIsNew(mobile.value());
        }
        UserId userId = new UserId("U-" + nextUserIdValue++);
        User user = new User(userId, email, mobile, password, fullName.trim(), role);
        usersById.put(userId, user);
        if (email != null) {
            userIdsByIdentifier.put(email.value(), userId);
        }
        if (mobile != null) {
            userIdsByIdentifier.put(mobile.value(), userId);
        }
        return user;
    }

    /**
     * EFFECTS: کاربر دارای ایمیل یا شماره موبایل داده‌شده را برمی‌گرداند؛
     * اگر موجود نباشد خطا می‌دهد.
     */
    User userByIdentifier(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            throw new IllegalArgumentException("ایمیل یا شماره موبایل نمی‌تواند خالی باشد");
        }
        UserId userId = userIdsByIdentifier.get(identifier.trim().toLowerCase(Locale.ROOT));
        if (userId == null) {
            throw new AccountNotFoundException("حسابی با این ایمیل یا شماره موبایل یافت نشد");
        }
        return usersById.get(userId);
    }

    Optional<User> findUser(UserId userId) {
        return Optional.ofNullable(usersById.get(userId));
    }

    /**
     * EFFECTS: اطلاعات پروفایل کاربر را برمی‌گرداند؛ رمز عبور هرگز در خروجی نمایش داده نمی‌شود.
     */
    public User viewProfile(UserId userId) {
        requireCurrentUser(userId);
        return requireUser(userId).profileSnapshot();
    }

    /**
     * REQUIRES: مقادیر جدید معتبر و برای کاربر دیگری ثبت‌نشده باشند.
     * MODIFIES: پروفایل کاربر.
     * EFFECTS: ایمیل، موبایل و نام کامل کاربر به‌روزرسانی می‌شود.
     */
    public void updateProfile(UserId userId, EmailAddress newEmail,
                              MobileNumber newMobile, String newFullName) {
        requireCurrentUser(userId);
        User user = requireUser(userId);
        if (newEmail == null && newMobile == null) {
            throw new IllegalArgumentException("حداقل یکی از ایمیل یا شماره موبایل الزامی است");
        }
        if (newFullName == null || newFullName.isBlank()) {
            throw new IllegalArgumentException("نام کامل نمی‌تواند خالی باشد");
        }
        if (newEmail != null) {
            ensureIdentifierIsAvailableFor(newEmail.value(), userId);
        }
        if (newMobile != null) {
            ensureIdentifierIsAvailableFor(newMobile.value(), userId);
        }
        // Perform all validation before changing the indices or the entity.
        if (user.email() != null) {
            userIdsByIdentifier.remove(user.email().value());
        }
        if (user.mobile() != null) {
            userIdsByIdentifier.remove(user.mobile().value());
        }
        user.updateProfile(newEmail, newMobile, newFullName);
        if (newEmail != null) {
            userIdsByIdentifier.put(newEmail.value(), userId);
        }
        if (newMobile != null) {
            userIdsByIdentifier.put(newMobile.value(), userId);
        }
    }

    /** Changes the stored password for the signed-in account. */
    public void changePassword(UserId userId, Password newPassword) {
        requireCurrentUser(userId);
        requireUser(userId).changePassword(newPassword);
    }

    /**
     * EFFECTS: آدرس جدید به آدرس‌های کاربر افزوده و برگردانده می‌شود.
     */
    public Address addAddress(UserId userId, AddressDetails details) {
        requireCurrentUser(userId);
        User user = requireUser(userId);
        Address address = new Address(new AddressId("A-" + nextAddressIdValue++), details);
        user.addAddress(address);
        return addressOf(userId, address.id());
    }

    /** Edits an address owned by the signed-in account. */
    public void updateAddress(UserId userId, AddressId addressId, AddressDetails newDetails) {
        requireCurrentUser(userId);
        requireUser(userId).updateAddress(addressId, newDetails);
    }

    /** Removes an address owned by the signed-in account. */
    public void removeAddress(UserId userId, AddressId addressId) {
        requireCurrentUser(userId);
        requireUser(userId).removeAddress(addressId);
    }

    /**
     * REQUIRES: آدرس به کاربر داده‌شده تعلق داشته باشد.
     * EFFECTS: آدرس درخواستی را برمی‌گرداند.
     */
    public Address addressOf(UserId userId, AddressId addressId) {
        requireCurrentUser(userId);
        return requireUser(userId).findAddressById(addressId)
                .orElseThrow(() -> new AddressNotFoundException(
                        "آدرس موردنظر به این کاربر تعلق ندارد"));
    }

    UserId currentUserId() {
        return currentUserId;
    }

    void setCurrentUserId(UserId userId) {
        this.currentUserId = userId;
    }

    void requireCurrentUser(UserId userId) {
        if (currentUserId == null || !currentUserId.equals(userId)) {
            throw new IllegalStateException("این عملیات فقط برای صاحب حساب مجاز است");
        }
    }

    User requireUser(UserId userId) {
        User user = usersById.get(userId);
        if (user == null) {
            throw new AccountNotFoundException("کاربر یافت نشد");
        }
        return user;
    }

    private void ensureIdentifierIsNew(String identifier) {
        if (userIdsByIdentifier.containsKey(identifier)) {
            throw new DuplicateAccountException(
                    "ایمیل یا شماره موبایل واردشده قبلاً ثبت شده است");
        }
    }

    private void ensureIdentifierIsAvailableFor(String identifier, UserId currentUserId) {
        UserId owner = userIdsByIdentifier.get(identifier);
        if (owner != null && !owner.equals(currentUserId)) {
            throw new DuplicateAccountException(
                    "ایمیل یا شماره موبایل واردشده متعلق به حساب دیگری است");
        }
    }
}
