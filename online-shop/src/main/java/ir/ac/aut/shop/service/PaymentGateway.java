package ir.ac.aut.shop.service;

import ir.ac.aut.shop.model.Money;
import ir.ac.aut.shop.model.OrderId;

/**
 * رابط انتزاعی درگاه پرداخت؛ تنها قرارداد رفتاری درگاه خارجی را مشخص می‌کند
 * و جزئیات پیاده‌سازی آن پنهان است.
 */
public interface PaymentGateway {

    /**
     * REQUIRES: orderId و amount غیر null و amount نامنفی باشد.
     * EFFECTS: نتیجه پرداخت مبلغ داده‌شده برای سفارش را همراه با مرجع درگاه برمی‌گرداند؛
     * هیچ وضعیت دیگری از سیستم را تغییر نمی‌دهد.
     */
    PaymentOutcome requestPayment(OrderId orderId, Money amount);
}
