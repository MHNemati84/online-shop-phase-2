package ir.ac.aut.shop.model;

import java.util.regex.Pattern;

public record MobileNumber(String value) {
    private static final Pattern MOBILE_PATTERN = Pattern.compile("^09\\d{9}$");

    public MobileNumber {
        if (value != null) {
            value = value.trim();
        }
        if (value == null || !MOBILE_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException(
                    "فرمت شماره موبایل نامعتبر است (نمونه صحیح: 09123456789)");
        }
    }
}
