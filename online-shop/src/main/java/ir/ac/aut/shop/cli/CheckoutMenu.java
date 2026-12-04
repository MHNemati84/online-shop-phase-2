package ir.ac.aut.shop.cli;

import ir.ac.aut.shop.model.Address;
import ir.ac.aut.shop.model.AddressId;
import ir.ac.aut.shop.model.Order;
import ir.ac.aut.shop.model.OrderId;
import ir.ac.aut.shop.model.Payment;
import ir.ac.aut.shop.model.PaymentStatus;
import ir.ac.aut.shop.model.User;
import ir.ac.aut.shop.service.OrderService;
import ir.ac.aut.shop.service.PaymentService;
import ir.ac.aut.shop.service.UserService;
import ir.ac.aut.shop.service.exception.ShopException;

import java.util.List;

/**
 * منوی فرایند خرید: ثبت سفارش، انتخاب آدرس، مشاهده مبلغ نهایی و پرداخت.
 */
public class CheckoutMenu {

    private final ConsoleIo io;
    private final UserService userService;
    private final OrderService orderService;
    private final PaymentService paymentService;

    public CheckoutMenu(ConsoleIo io, UserService userService,
                        OrderService orderService, PaymentService paymentService) {
        this.io = io;
        this.userService = userService;
        this.orderService = orderService;
        this.paymentService = paymentService;
    }

    public void show(User user) {
        while (true) {
            io.printSeparator();
            io.printLine("=== ثبت سفارش و پرداخت ===");
            io.printLine("1. شروع فرایند خرید (ثبت سفارش)");
            io.printLine("2. مشاهده سفارش‌های در انتظار پرداخت و پرداخت");
            io.printLine("0. بازگشت");
            int choice = io.readInt("گزینه موردنظر را انتخاب کنید:");
            switch (choice) {
                case 1 -> startCheckout(user);
                case 2 -> payPendingOrder(user);
                case 0 -> {
                    return;
                }
                default -> io.printError("گزینه انتخابی معتبر نیست.");
            }
        }
    }

    private void startCheckout(User user) {
        try {
            Address shippingAddress = selectShippingAddress(user);
            Order order = orderService.placeOrder(user.id(), shippingAddress.id());
            io.printSeparator();
            io.printLine("سفارش " + order.id().value() + " با موفقیت ثبت شد.");
            io.printLine("مبلغ نهایی سفارش (محاسبه‌شده توسط سیستم): "
                    + orderService.finalAmountOf(order.id()).amount());
            payOrder(order.id());
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    /**
     * EFFECTS: آدرس ارسال را از میان آدرس‌های همان کاربر انتخاب می‌کند.
     */
    private Address selectShippingAddress(User user) {
        List<Address> addresses = userService.viewProfile(user.id()).addresses();
        if (addresses.isEmpty()) {
            throw new IllegalArgumentException(
                    "ابتدا از بخش پروفایل، آدرس ارسال ثبت کنید.");
        }
        io.printLine("آدرس‌های شما:");
        for (Address address : addresses) {
            io.printLine("[" + address.id().value() + "] " + address.title()
                    + (address.isDefaultAddress() ? " (پیش‌فرض)" : "")
                    + " - " + address.city() + "، " + address.streetAddress());
        }
        AddressId addressId = new AddressId(io.readNonEmptyLine("شناسه آدرس ارسال:"));
        return userService.addressOf(user.id(), addressId);
    }

    private void payPendingOrder(User user) {
        try {
            List<Order> payableOrders = orderService.ordersOf(user.id()).stream()
                    .filter(Order::isPayable)
                    .toList();
            if (payableOrders.isEmpty()) {
                io.printLine("سفارشی در انتظار پرداخت ندارید.");
                return;
            }
            io.printLine("سفارش‌های قابل پرداخت:");
            for (Order order : payableOrders) {
                io.printLine("[" + order.id().value() + "] مبلغ: "
                        + orderService.finalAmountOf(order.id()).amount()
                        + " | وضعیت: " + order.status().displayName());
            }
            OrderId orderId = new OrderId(io.readNonEmptyLine("شناسه سفارش موردنظر:"));
            Order order = orderService.viewOrderDetails(user.id(), orderId);
            io.printLine("مبلغ نهایی سفارش " + order.id().value() + ": "
                    + orderService.finalAmountOf(order.id()).amount());
            payOrder(orderId);
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private void payOrder(OrderId orderId) {
        if (!io.confirm("اکنون پرداخت انجام شود؟")) {
            io.printLine("پرداخت به بعد موکول شد؛ از گزینه ۲ می‌توانید پرداخت کنید.");
            return;
        }
        try {
            Payment payment = paymentService.payOrder(orderId);
            printPaymentResult(payment);
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }

    private void printPaymentResult(Payment payment) {
        if (payment.status() == PaymentStatus.SUCCESSFUL) {
            io.printLine("پرداخت با موفقیت انجام شد؛ سفارش «پرداخت‌شده» ثبت شد.");
        } else {
            io.printLine("پرداخت ناموفق بود؛ وضعیت سفارش «پرداخت ناموفق» ثبت شد"
                    + " و در صورت امکان می‌توانید دوباره پرداخت کنید.");
        }
        io.printLine("وضعیت پرداخت: " + payment.status().displayName());
    }
}
