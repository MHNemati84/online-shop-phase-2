package ir.ac.aut.shop.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * شیء مقداری مبلغ؛ همیشه نامنفی و با حداکثر دو رقم اعشار.
 */
public record Money(BigDecimal amount) implements Comparable<Money> {

    public Money {
        if (amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException("مبلغ نمی‌تواند منفی یا خالی باشد");
        }
        amount = amount.setScale(2, RoundingMode.HALF_UP);
    }

    public static Money zero() {
        return new Money(BigDecimal.ZERO);
    }

    public static Money of(String amountText) {
        try {
            return new Money(new BigDecimal(amountText));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("مبلغ واردشده عدد نیست");
        }
    }

    /**
     * EFFECTS: مجموع این مبلغ و مبلغ دیگر را برمی‌گرداند؛ هیچ مقداری را تغییر نمی‌دهد.
     */
    public Money add(Money other) {
        return new Money(amount.add(other.amount));
    }

    /**
     * EFFECTS: حاصل‌ضرب این مبلغ در ضریب داده‌شده را برمی‌گرداند؛ هیچ مقداری را تغییر نمی‌دهد.
     */
    public Money multiply(int factor) {
        return new Money(amount.multiply(BigDecimal.valueOf(factor)));
    }

    public boolean isGreaterThan(Money other) {
        return amount.compareTo(other.amount) > 0;
    }

    public boolean isLessThan(Money other) {
        return amount.compareTo(other.amount) < 0;
    }

    @Override
    public int compareTo(Money other) {
        return amount.compareTo(other.amount);
    }
}
