package ir.ac.aut.shop.model;

import java.time.LocalDateTime;
import java.util.List;

/**
 * موجودیت سفارش؛ تصویر ثابت اقلام، آدرس ارسال و مبلغ نهایی در لحظه ثبت.
 * وضعیت سفارش تنها از مسیر پرداخت تغییر می‌کند.
 */
public class Order {

    private final OrderId id;
    private final UserId customerId;
    private final ShippingAddress shippingAddress;
    private final List<OrderLine> orderLines;
    private final Money totalAmount;
    private final LocalDateTime createdAt;
    private final OrderStatus status;

    /**
     * REQUIRES: تمام ورودی‌ها غیر null و orderLines غیرخالی باشد.
     * EFFECTS: سفارشی با وضعیت «در انتظار پرداخت» ساخته می‌شود.
     */
    public Order(OrderId id, UserId customerId, ShippingAddress shippingAddress,
                 List<OrderLine> orderLines, Money totalAmount, LocalDateTime createdAt) {
        if (id == null || customerId == null || shippingAddress == null
                || totalAmount == null || createdAt == null) {
            throw new IllegalArgumentException("اجزای سفارش نمی‌توانند خالی باشند");
        }
        if (orderLines == null || orderLines.isEmpty()) {
            throw new IllegalArgumentException("سفارش باید حداقل یک قلم داشته باشد");
        }
        this.id = id;
        this.customerId = customerId;
        this.shippingAddress = shippingAddress;
        this.orderLines = List.copyOf(orderLines);
        Money calculatedTotal = this.orderLines.stream()
                .map(OrderLine::lineTotal)
                .reduce(Money.zero(), Money::add);
        if (calculatedTotal.compareTo(totalAmount) != 0) {
            throw new IllegalArgumentException("مبلغ سفارش باید با مجموع اقلام برابر باشد");
        }
        this.totalAmount = totalAmount;
        this.createdAt = createdAt;
        this.status = OrderStatus.AWAITING_PAYMENT;
    }

    private Order(Order source, OrderStatus status) {
        this.id = source.id;
        this.customerId = source.customerId;
        this.shippingAddress = source.shippingAddress;
        this.orderLines = source.orderLines;
        this.totalAmount = source.totalAmount;
        this.createdAt = source.createdAt;
        this.status = status;
    }

    /**
     * EFFECTS: برای سفارش قابل پرداخت، نسخه‌ای با وضعیت «پرداخت‌شده» می‌سازد؛
     * در غیر این صورت خطا پرتاب می‌شود.
     */
    public Order withPaidStatus() {
        if (!isPayable()) {
            throw new IllegalStateException("این سفارش در وضعیت قابل پرداخت نیست");
        }
        return new Order(this, OrderStatus.PAID);
    }

    /**
     * EFFECTS: برای سفارش قابل پرداخت، نسخه‌ای با وضعیت «پرداخت ناموفق» می‌سازد
     * تا امکان اقدام مجدد باقی بماند.
     */
    public Order withFailedPaymentStatus() {
        if (!isPayable()) {
            throw new IllegalStateException("وضعیت این سفارش اجازه ثبت پرداخت ناموفق را نمی‌دهد");
        }
        return new Order(this, OrderStatus.PAYMENT_FAILED);
    }

    /**
     * EFFECTS: سفارش تا زمانی که پرداخت‌شده نباشد قابل پرداخت مجدد است.
     */
    public boolean isPayable() {
        return status == OrderStatus.AWAITING_PAYMENT || status == OrderStatus.PAYMENT_FAILED;
    }

    public boolean containsProduct(ProductId productId) {
        return orderLines.stream()
                .anyMatch(line -> line.productId().equals(productId));
    }

    /**
     * EFFECTS: فهرست تغییرناپذیر اقلام سفارش را برمی‌گرداند.
     */
    public List<OrderLine> orderLines() {
        return orderLines;
    }

    public OrderId id() {
        return id;
    }

    public UserId customerId() {
        return customerId;
    }

    public ShippingAddress shippingAddress() {
        return shippingAddress;
    }

    public Money totalAmount() {
        return totalAmount;
    }

    public LocalDateTime createdAt() {
        return createdAt;
    }

    public OrderStatus status() {
        return status;
    }
}
