package ir.ac.aut.shop.model;

import java.time.LocalDateTime;

/**
 * موجودیت پرداخت؛ نتیجه یک اقدام پرداخت برای یک سفارش.
 * یک پرداخت موفق هرگز دوباره ثبت نمی‌شود.
 */
public class Payment {

    private final PaymentId id;
    private final OrderId orderId;
    private final Money amount;
    private final String gatewayReference;
    private final LocalDateTime createdAt;
    private PaymentStatus status;

    public Payment(PaymentId id, OrderId orderId, Money amount,
                   String gatewayReference, LocalDateTime createdAt) {
        if (id == null || orderId == null || amount == null || createdAt == null) {
            throw new IllegalArgumentException("اجزای پرداخت نمی‌توانند خالی باشند");
        }
        this.id = id;
        this.orderId = orderId;
        this.amount = amount;
        this.gatewayReference = gatewayReference == null ? "" : gatewayReference;
        this.createdAt = createdAt;
        this.status = PaymentStatus.FAILED;
    }

    /**
     * MODIFIES: این پرداخت.
     * EFFECTS: وضعیت پرداخت «موفق» می‌شود؛ فقط یک بار قابل فراخوانی است.
     */
    public void markSuccessful() {
        if (status == PaymentStatus.SUCCESSFUL) {
            throw new IllegalStateException("این پرداخت قبلاً موفق ثبت شده است");
        }
        this.status = PaymentStatus.SUCCESSFUL;
    }

    /**
     * MODIFIES: این پرداخت.
     * EFFECTS: وضعیت پرداخت «ناموفق» می‌شود.
     */
    public void markFailed() {
        if (status == PaymentStatus.SUCCESSFUL) {
            throw new IllegalStateException("پرداخت موفق را نمی‌توان ناموفق کرد");
        }
        this.status = PaymentStatus.FAILED;
    }

    /** Returns a detached copy of the payment attempt. */
    public Payment snapshot() {
        Payment copy = new Payment(id, orderId, amount, gatewayReference, createdAt);
        copy.status = status;
        return copy;
    }

    public PaymentId id() {
        return id;
    }

    public OrderId orderId() {
        return orderId;
    }

    public Money amount() {
        return amount;
    }

    public String gatewayReference() {
        return gatewayReference;
    }

    public LocalDateTime createdAt() {
        return createdAt;
    }

    public PaymentStatus status() {
        return status;
    }
}
