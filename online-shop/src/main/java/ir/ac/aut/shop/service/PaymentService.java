package ir.ac.aut.shop.service;

import ir.ac.aut.shop.model.Money;
import ir.ac.aut.shop.model.Order;
import ir.ac.aut.shop.model.OrderId;
import ir.ac.aut.shop.model.Payment;
import ir.ac.aut.shop.model.PaymentId;
import ir.ac.aut.shop.service.exception.PaymentNotAllowedException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * سرویس پرداخت؛ تنها پرداخت تأییدشده توسط درگاه، سفارش را پرداخت‌شده می‌کند.
 */
public class PaymentService {

    private final OrderService orderService;
    private final PaymentGateway paymentGateway;
    private final Map<PaymentId, Payment> paymentsById = new HashMap<>();
    private final Map<String, PaymentId> successfulPaymentIdsByReference = new HashMap<>();
    private long nextPaymentIdValue = 1;

    public PaymentService(OrderService orderService, PaymentGateway paymentGateway) {
        this.orderService = orderService;
        this.paymentGateway = paymentGateway;
    }

    /**
     * REQUIRES: سفارش موجود و هنوز قابل پرداخت باشد؛ کاربر نمی‌تواند مبلغ پرداخت را تغییر دهد.
     * MODIFIES: سفارش، موجودی محصولات، سبد خرید کاربر و سابقه پرداخت.
     * EFFECTS: درخواست پرداخت به درگاه ارسال می‌شود؛ تنها در صورت تأیید درگاه و
     * برابری مبلغ پرداخت‌شده با مبلغ سفارش و یکتایی و غیرخالی بودن مرجع درگاه،
     * وضعیت سفارش «پرداخت‌شده» می‌شود.
     * پرداخت ناموفق سفارش را پرداخت‌شده نمی‌کند و امکان پرداخت مجدد باقی می‌ماند.
     */
    public Payment payOrder(OrderId orderId) {
        Order order = orderService.orderForCurrentUser(orderId);
        if (!order.isPayable()) {
            throw new PaymentNotAllowedException(
                    "این سفارش قبلاً پرداخت شده است و قابل پرداخت مجدد نیست");
        }
        // Refuse a payment attempt before calling the gateway if fulfilment is impossible.
        orderService.ensureOrderIsFulfillable(orderId);
        PaymentOutcome outcome = paymentGateway.requestPayment(order.id(), order.totalAmount());
        Payment payment = new Payment(
                new PaymentId("PAY-" + nextPaymentIdValue++),
                orderId,
                order.totalAmount(),
                outcome.referenceNumber(),
                LocalDateTime.now());
        paymentsById.put(payment.id(), payment);
        if (isConfirmedPayment(outcome, order)) {
            confirmPayment(payment, order);
        } else {
            orderService.markOrderPaymentFailed(orderId);
            payment.markFailed();
        }
        return payment.snapshot();
    }

    /**
     * REQUIRES: نتیجه درگاه برای این پرداخت و سفارش قابل پرداخت تأیید شده باشد.
     * MODIFIES: پرداخت، سفارش، موجودی محصولات و سبد خرید کاربر.
     * EFFECTS: پرداخت موفق ثبت می‌شود؛ یک پرداخت موفق دوباره ثبت نمی‌شود.
     */
    private void confirmPayment(Payment payment, Order order) {
        orderService.markOrderPaid(order.id());
        payment.markSuccessful();
        successfulPaymentIdsByReference.put(payment.gatewayReference(), payment.id());
    }

    /**
     * EFFECTS: تنها وقتی true است که درگاه پرداخت را تأیید کرده باشد و
     * مبلغ پرداخت‌شده دقیقاً با مبلغ سفارش برابر باشد و مرجع جدید و غیرخالی باشد.
     */
    private boolean isConfirmedPayment(PaymentOutcome outcome, Order order) {
        return outcome.isSuccessful()
                && outcome.paidAmount().amount().compareTo(order.totalAmount().amount()) == 0
                && !outcome.referenceNumber().isBlank()
                && !successfulPaymentIdsByReference.containsKey(outcome.referenceNumber());
    }
}
