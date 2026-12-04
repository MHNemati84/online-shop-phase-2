package ir.ac.aut.shop.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * موجودیت کاربر؛ حساب مشتری یا مدیر فروشگاه به همراه آدرس‌های ثبت‌شده.
 */
public class User {

    private final UserId id;
    private final UserRole role;
    private EmailAddress email;
    private MobileNumber mobile;
    private Password password;
    private String fullName;
    private final List<Address> addresses = new ArrayList<>();

    public User(UserId id, EmailAddress email, MobileNumber mobile,
                Password password, String fullName, UserRole role) {
        if (id == null || (email == null && mobile == null) || password == null || role == null) {
            throw new IllegalArgumentException("اطلاعات حساب کاربری نمی‌تواند خالی باشد");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("نام کامل نمی‌تواند خالی باشد");
        }
        this.id = id;
        this.email = email;
        this.mobile = mobile;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
    }

    private User(User source) {
        this.id = source.id;
        this.role = source.role;
        this.email = source.email;
        this.mobile = source.mobile;
        this.fullName = source.fullName;
        this.addresses.addAll(source.addresses());
    }

    /**
     * REQUIRES: ورودی‌ها غیر null و نام‌خانوادگی خالی نباشد.
     * MODIFIES: این کاربر.
     * EFFECTS: ایمیل، موبایل و نام کامل به‌روزرسانی می‌شوند؛ شناسه، رمز و آدرس‌ها تغییر نمی‌کنند.
     */
    public void updateProfile(EmailAddress newEmail, MobileNumber newMobile, String newFullName) {
        if (newEmail == null && newMobile == null) {
            throw new IllegalArgumentException("حداقل یکی از ایمیل یا شماره موبایل الزامی است");
        }
        if (newFullName == null || newFullName.isBlank()) {
            throw new IllegalArgumentException("نام کامل نمی‌تواند خالی باشد");
        }
        this.email = newEmail;
        this.mobile = newMobile;
        this.fullName = newFullName;
    }

    /**
     * REQUIRES: newPassword غیر null باشد.
     * MODIFIES: این کاربر.
     * EFFECTS: رمز عبور با رمزنگاری‌شده مقدار جدید جایگزین می‌شود.
     */
    public void changePassword(Password newPassword) {
        if (newPassword == null) {
            throw new IllegalArgumentException("رمز عبور جدید نمی‌تواند خالی باشد");
        }
        this.password = newPassword;
    }

    public boolean passwordMatches(String plainText) {
        return password != null && password.matches(plainText);
    }

    /**
     * REQUIRES: address غیر null باشد.
     * MODIFIES: این کاربر.
     * EFFECTS: آدرس به انتهای فهرست آدرس‌ها افزوده می‌شود؛ اگر پیش‌فرض باشد
     * سایر آدرس‌ها غیرپیش‌فرض می‌شوند و اگر تنها آدرس کاربر باشد به صورت پیش‌فرض ثبت می‌شود.
     */
    public void addAddress(Address address) {
        if (address == null) {
            throw new IllegalArgumentException("آدرس نمی‌تواند خالی باشد");
        }
        Address ownedAddress = new Address(address.id(), address.details());
        if (addresses.isEmpty()) {
            ownedAddress.markAsDefault();
            addresses.add(ownedAddress);
            return;
        }
        if (ownedAddress.isDefaultAddress()) {
            addresses.forEach(Address::markAsNonDefault);
        }
        addresses.add(ownedAddress);
    }

    /**
     * REQUIRES: newDetails غیر null و آدرس با شناسه داده‌شده موجود باشد.
     * MODIFIES: این کاربر.
     * EFFECTS: مشخصات آدرس موردنظر به‌روزرسانی می‌شود؛ اگر جزئیات جدید آن را پیش‌فرض
     * کرده باشد، سایر آدرس‌ها غیرپیش‌فرض می‌شوند.
     */
    public void updateAddress(AddressId addressId, AddressDetails newDetails) {
        Address address = findStoredAddressById(addressId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "آدرس موردنظر برای این کاربر یافت نشد"));
        if (newDetails == null) {
            throw new IllegalArgumentException("مشخصات جدید آدرس نمی‌تواند خالی باشد");
        }
        boolean wasDefault = address.isDefaultAddress();
        boolean shouldBecomeDefault = newDetails.defaultAddress() || addresses.size() == 1;
        AddressDetails detailsToApply = shouldBecomeDefault == newDetails.defaultAddress()
                ? newDetails
                : copyWithDefaultFlag(newDetails, shouldBecomeDefault);
        if (shouldBecomeDefault) {
            addresses.stream()
                    .filter(other -> !other.id().equals(addressId))
                    .forEach(Address::markAsNonDefault);
        } else if (wasDefault) {
            addresses.stream()
                    .filter(other -> !other.id().equals(addressId))
                    .findFirst().orElseThrow().markAsDefault();
        }
        address.updateDetails(detailsToApply);
    }

    /**
     * MODIFIES: این کاربر.
     * EFFECTS: آدرس با شناسه داده‌شده حذف می‌شود؛ اگر آدرس پیش‌فرض بود و آدرس دیگری
     * باقی مانده باشد، نخستین آدرس باقی‌مانده پیش‌فرض می‌شود.
     */
    public void removeAddress(AddressId addressId) {
        Address address = findStoredAddressById(addressId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "آدرس موردنظر برای این کاربر یافت نشد"));
        boolean wasDefault = address.isDefaultAddress();
        addresses.remove(address);
        if (wasDefault && !addresses.isEmpty()) {
            addresses.get(0).markAsDefault();
        }
    }

    public Optional<Address> findAddressById(AddressId addressId) {
        return findStoredAddressById(addressId)
                .map(address -> new Address(address.id(), address.details()));
    }

    private Optional<Address> findStoredAddressById(AddressId addressId) {
        return addresses.stream()
                .filter(address -> address.id().equals(addressId))
                .findFirst();
    }

    /**
     * EFFECTS: فهرستی غیرقابل تغییر از نسخه‌های مستقل آدرس‌ها برمی‌گرداند.
     */
    public List<Address> addresses() {
        return addresses.stream()
                .map(address -> new Address(address.id(), address.details()))
                .toList();
    }

    private AddressDetails copyWithDefaultFlag(AddressDetails details, boolean defaultFlag) {
        return new AddressDetails(
                details.recipientName(),
                details.phoneNumber(),
                details.country(),
                details.city(),
                details.streetAddress(),
                details.postalCode(),
                details.title(),
                defaultFlag);
    }

    /** Returns a detached profile and omits the password verifier. */
    public User profileSnapshot() {
        return new User(this);
    }

    public UserId id() {
        return id;
    }

    public EmailAddress email() {
        return email;
    }

    public MobileNumber mobile() {
        return mobile;
    }

    public String fullName() {
        return fullName;
    }

    public UserRole role() {
        return role;
    }
}
