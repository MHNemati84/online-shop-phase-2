package ir.ac.aut.shop.service;

import ir.ac.aut.shop.model.Money;

/**
 * شیء مقداری نتیجه پرداخت از دید درگاه؛ مبلغ پرداخت‌شده و مرجع تراکنش را در بر دارد.
 */
public record PaymentOutcome(boolean approved, Money paidAmount, String referenceNumber) {

    public PaymentOutcome {
        if (paidAmount == null) {
            throw new IllegalArgumentException("مبلغ نتیجه پرداخت نمی‌تواند خالی باشد");
        }
        if (referenceNumber == null) {
            referenceNumber = "";
        }
    }

    public boolean isSuccessful() {
        return approved;
    }
}
