package ir.ac.aut.shop.model;

import java.util.regex.Pattern;

/**
 * شیء مقداری مشخصات کامل یک آدرس (بدون شناسه)؛ برای ایجاد و ویرایش آدرس به کار می‌رود.
 */
public record AddressDetails(
        String recipientName,
        MobileNumber phoneNumber,
        String country,
        String city,
        String streetAddress,
        String postalCode,
        String title,
        boolean defaultAddress) {

    private static final Pattern POSTAL_CODE_PATTERN = Pattern.compile("^\\d{10}$");

    public AddressDetails {
        if (phoneNumber == null) {
            throw new IllegalArgumentException("شماره تلفن گیرنده الزامی است");
        }
        requireNonBlank(recipientName, "نام گیرنده");
        requireNonBlank(country, "کشور");
        requireNonBlank(city, "شهر");
        requireNonBlank(streetAddress, "آدرس");
        requireNonBlank(title, "عنوان آدرس");
        if (postalCode == null || !POSTAL_CODE_PATTERN.matcher(postalCode).matches()) {
            throw new IllegalArgumentException("کد پستی باید ۱۰ رقم باشد");
        }
    }

    private static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " نمی‌تواند خالی باشد");
        }
    }
}
