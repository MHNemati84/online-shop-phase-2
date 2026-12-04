package ir.ac.aut.shop.model;

/**
 * موجودیت آدرس؛ نسخه قابل ویرایش مشخصات آدرس برای پروفایل کاربر.
 */
public class Address {

    private final AddressId id;
    private AddressDetails details;

    public Address(AddressId id, AddressDetails details) {
        if (id == null || details == null) {
            throw new IllegalArgumentException("شناسه و مشخصات آدرس نمی‌توانند خالی باشند");
        }
        this.id = id;
        this.details = details;
    }

    /**
     * REQUIRES: newDetails غیر null و معتبر باشد.
     * MODIFIES: این آدرس.
     * EFFECTS: مشخصات آدرس با مقادیر جدید جایگزین می‌شود؛ شناسه تغییری نمی‌کند.
     */
    public void updateDetails(AddressDetails newDetails) {
        if (newDetails == null) {
            throw new IllegalArgumentException("مشخصات جدید آدرس نمی‌تواند خالی باشد");
        }
        this.details = newDetails;
    }

    public void markAsDefault() {
        details = new AddressDetails(
                details.recipientName(),
                details.phoneNumber(),
                details.country(),
                details.city(),
                details.streetAddress(),
                details.postalCode(),
                details.title(),
                true);
    }

    public void markAsNonDefault() {
        details = new AddressDetails(
                details.recipientName(),
                details.phoneNumber(),
                details.country(),
                details.city(),
                details.streetAddress(),
                details.postalCode(),
                details.title(),
                false);
    }

    public AddressId id() {
        return id;
    }

    public AddressDetails details() {
        return details;
    }

    public String recipientName() {
        return details.recipientName();
    }

    public MobileNumber phoneNumber() {
        return details.phoneNumber();
    }

    public String country() {
        return details.country();
    }

    public String city() {
        return details.city();
    }

    public String streetAddress() {
        return details.streetAddress();
    }

    public String postalCode() {
        return details.postalCode();
    }

    public String title() {
        return details.title();
    }

    public boolean isDefaultAddress() {
        return details.defaultAddress();
    }
}
