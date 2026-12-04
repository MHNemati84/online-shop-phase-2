package ir.ac.aut.shop.service;

import ir.ac.aut.shop.model.Money;
import ir.ac.aut.shop.model.OrderId;

import java.util.UUID;
import java.util.function.BooleanSupplier;

/**
 * پیاده‌سازی شبیه‌سازی‌شده درگاه پرداخت.
 * تصمیم تأیید یا رد پرداخت از منبع خارجی (Supplier) گرفته می‌شود تا
 * این کلاس به هیچ لایه دیگری وابسته نباشد.
 */
public class SimulatedPaymentGateway implements PaymentGateway {

    private final BooleanSupplier approvalSource;

    public SimulatedPaymentGateway(BooleanSupplier approvalSource) {
        if (approvalSource == null) {
            throw new IllegalArgumentException("منبع تصمیم درگاه پرداخت نمی‌تواند خالی باشد");
        }
        this.approvalSource = approvalSource;
    }

    @Override
    public PaymentOutcome requestPayment(OrderId orderId, Money amount) {
        boolean approved = approvalSource.getAsBoolean();
        String referenceNumber = "TRN-" + UUID.randomUUID();
        return new PaymentOutcome(approved, amount, referenceNumber);
    }
}
