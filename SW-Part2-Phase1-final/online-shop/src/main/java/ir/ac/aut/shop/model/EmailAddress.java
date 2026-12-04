package ir.ac.aut.shop.model;

import java.util.Locale;
import java.util.regex.Pattern;

public record EmailAddress(String value) {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public EmailAddress {
        if (value != null) {
            value = value.trim();
        }
        if (value == null || !EMAIL_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("فرمت ایمیل نامعتبر است");
        }
        value = value.toLowerCase(Locale.ROOT);
    }
}
