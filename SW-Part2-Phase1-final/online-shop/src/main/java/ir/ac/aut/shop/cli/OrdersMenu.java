package ir.ac.aut.shop.cli;

import ir.ac.aut.shop.model.Order;
import ir.ac.aut.shop.model.OrderId;
import ir.ac.aut.shop.model.OrderLine;
import ir.ac.aut.shop.model.User;
import ir.ac.aut.shop.service.OrderService;
import ir.ac.aut.shop.service.exception.ShopException;

import java.util.List;

/**
 * منوی مشاهده سفارش‌ها و جزئیات آن‌ها.
 */
public class OrdersMenu {

    private final ConsoleIo io;
    private final OrderService orderService;

    public OrdersMenu(ConsoleIo io, OrderService orderService) {
        this.io = io;
        this.orderService = orderService;
    }

    public void show(User user) {
        while (true) {
            io.printSeparator();
            io.printLine("=== سفارش‌های من ===");
            io.printLine("1. مشاهده سفارش‌های قبلی");
            io.printLine("2. مشاهده جزئیات سفارش");
            io.printLine("0. بازگشت");
            int choice = io.readInt("گزینه موردنظر را انتخاب کنید:");
            switch (choice) {
                case 1 -> listOrders(user);
                case 2 -> viewOrderDetails(user);
                case 0 -> {
                    return;
                }
                default -> io.printError("گزینه انتخابی معتبر نیست.");
            }
        }
    }

    private void listOrders(User user) {
        List<Order> orders = orderService.ordersOf(user.id());
        if (orders.isEmpty()) {
            io.printLine("هنوز سفارشی ثبت نکرده‌اید.");
            return;
        }
        for (Order order : orders) {
            io.printLine("[" + order.id().value() + "] مبلغ: " + order.totalAmount().amount()
                    + " | تعداد اقلام: " + order.orderLines().size()
                    + " | وضعیت: " + order.status().displayName()
                    + " | تاریخ ثبت: " + order.createdAt().toLocalDate());
        }
    }

    private void viewOrderDetails(User user) {
        try {
            OrderId orderId = new OrderId(io.readNonEmptyLine("شناسه سفارش:"));
            Order order = orderService.viewOrderDetails(user.id(), orderId);
            io.printSeparator();
            io.printLine("شناسه سفارش: " + order.id().value());
            io.printLine("وضعیت: " + order.status().displayName());
            io.printLine("تاریخ ثبت: " + order.createdAt());
            io.printLine("آدرس ارسال: " + order.shippingAddress().country() + "، "
                    + order.shippingAddress().city() + "، "
                    + order.shippingAddress().streetAddress()
                    + " (گیرنده: " + order.shippingAddress().recipientName() + ")");
            io.printLine("اقلام سفارش:");
            for (OrderLine line : order.orderLines()) {
                io.printLine("- " + line.productName()
                        + " | تعداد: " + line.quantity().value()
                        + " | قیمت واحد: " + line.unitPrice().amount()
                        + " | مبلغ قلم: " + line.lineTotal().amount());
            }
            io.printLine("مبلغ نهایی سفارش: " + order.totalAmount().amount());
        } catch (IllegalArgumentException | IllegalStateException
                 | ShopException exception) {
            io.printError(exception.getMessage());
        }
    }
}
