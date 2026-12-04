package ir.ac.aut.shop.model;

/**
 * شیء مقداری تصویر لحظه‌ای از آدرس ارسال، هنگام ثبت سفارش.
 * پس از ثبت سفارش، ویرایش آدرس‌های کاربر این مقدار را تغییر نمی‌دهد.
 */
public record ShippingAddress(
        String recipientName,
        String phoneNumber,
        String country,
        String city,
        String streetAddress,
        String postalCode) {

    public ShippingAddress {
        if (recipientName == null || country == null || city == null
                || streetAddress == null || postalCode == null || phoneNumber == null) {
            throw new IllegalArgumentException("اجزای آدرس ارسال نمی‌توانند خالی باشند");
        }
    }

    public static ShippingAddress from(Address address) {
        return new ShippingAddress(
                address.recipientName(),
                address.phoneNumber().value(),
                address.country(),
                address.city(),
                address.streetAddress(),
                address.postalCode());
    }
}
