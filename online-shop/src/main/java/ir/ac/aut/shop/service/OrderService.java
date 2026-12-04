package ir.ac.aut.shop.service;

import ir.ac.aut.shop.model.Address;
import ir.ac.aut.shop.model.AddressId;
import ir.ac.aut.shop.model.Cart;
import ir.ac.aut.shop.model.CartLine;
import ir.ac.aut.shop.model.Money;
import ir.ac.aut.shop.model.Order;
import ir.ac.aut.shop.model.OrderId;
import ir.ac.aut.shop.model.OrderLine;
import ir.ac.aut.shop.model.OrderStatus;
import ir.ac.aut.shop.model.Product;
import ir.ac.aut.shop.model.ProductId;
import ir.ac.aut.shop.model.Quantity;
import ir.ac.aut.shop.model.ShippingAddress;
import ir.ac.aut.shop.model.UserId;
import ir.ac.aut.shop.service.exception.AddressNotFoundException;
import ir.ac.aut.shop.service.exception.EmptyCartException;
import ir.ac.aut.shop.service.exception.InsufficientStockException;
import ir.ac.aut.shop.service.exception.OrderNotFoundException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * سرویس ثبت و مدیریت سفارش‌ها؛ ذخیره‌سازی درون‌حافظه‌ای.
 */
public class OrderService {

    private final UserService userService;
    private final CartService cartService;
    private final ProductService productService;
    private final AuthService authService;
    private final PaymentService paymentService;
    private final Map<OrderId, Order> ordersById = new HashMap<>();
    private long nextOrderIdValue = 1;

    public OrderService(UserService userService, CartService cartService,
                        ProductService productService, AuthService authService,
                        PaymentGateway paymentGateway) {
        this.userService = userService;
        this.cartService = cartService;
        this.productService = productService;
        this.authService = authService;
        this.paymentService = new PaymentService(this, paymentGateway);
    }

    /** Returns the payment service bound to this order registry and its configured gateway. */
    public PaymentService paymentService() {
        return paymentService;
    }

    /**
     * REQUIRES: کاربر وارد حساب شده باشد، سبد خرید او خالی نباشد، همه محصولات هنوز
     * فعال و به اندازه سبد موجود باشند و آدرس به همان کاربر تعلق داشته باشد.
     * EFFECTS: سفارشی با وضعیت «در انتظار پرداخت» ثبت و برگردانده می‌شود؛
     * مبلغ نهایی توسط سیستم از روی سبد محاسبه می‌شود.
     */
    public Order placeOrder(UserId customerId, AddressId shippingAddressId) {
        Cart cart = cartService.viewCart(customerId);
        if (cart.isEmpty()) {
            throw new EmptyCartException("سبد خرید خالی است و امکان ثبت سفارش وجود ندارد");
        }
        validateCartIsStillPurchasable(cart);
        Address shippingAddress = userService.addressOf(customerId, shippingAddressId);
        Order order = new Order(
                new OrderId("O-" + nextOrderIdValue++),
                customerId,
                ShippingAddress.from(shippingAddress),
                buildOrderLines(cart),
                cart.totalAmount(),
                LocalDateTime.now());
        ordersById.put(order.id(), order);
        return order;
    }

    /**
     * EFFECTS: مبلغ نهایی سفارش را که تنها توسط سیستم محاسبه می‌شود برمی‌گرداند.
     */
    public Money finalAmountOf(OrderId orderId) {
        return orderForCurrentUser(orderId).totalAmount();
    }

    /**
     * EFFECTS: سفارش‌های پیشین کاربر را از جدیدترین به قدیمی‌ترین برمی‌گرداند؛
     * وضعیت هر سفارش مشخص است.
     */
    public List<Order> ordersOf(UserId customerId) {
        authService.requireCurrentUser(customerId);
        return ordersById.values().stream()
                .filter(order -> order.customerId().equals(customerId))
                .sorted(Comparator.comparing(Order::createdAt).reversed())
                .toList();
    }

    /**
     * REQUIRES: سفارش موجود و متعلق به همان کاربر باشد.
     * EFFECTS: جزئیات کامل سفارش شامل اقلام، مبلغ، آدرس و وضعیت را برمی‌گرداند.
     */
    public Order viewOrderDetails(UserId customerId, OrderId orderId) {
        authService.requireCurrentUser(customerId);
        Order order = findOrder(orderId);
        if (!order.customerId().equals(customerId)) {
            throw new OrderNotFoundException("سفارش موردنظر به این کاربر تعلق ندارد");
        }
        return order;
    }

    /**
     * EFFECTS: تمام سفارش‌های فروشگاه را برای مدیر برمی‌گرداند؛
     * اطلاعات حساس پرداخت در این فهرست نمایش داده نمی‌شود.
     */
    public List<Order> listAllOrders() {
        authService.requireAdmin();
        return ordersById.values().stream()
                .sorted(Comparator.comparing(Order::createdAt).reversed())
                .toList();
    }

    /**
     * EFFECTS: سفارش‌های فروشگاه را بر اساس وضعیت مشخص فیلتر می‌کند.
     */
    public List<Order> listOrdersByStatus(OrderStatus status) {
        return listAllOrders().stream()
                .filter(order -> order.status() == status)
                .toList();
    }

    /**
     * EFFECTS: بررسی می‌کند کاربر محصول داده‌شده را در سفارشی پرداخت‌شده خریداری کرده باشد.
     */
    boolean hasPurchased(UserId customerId, ProductId productId) {
        return ordersOf(customerId).stream()
                .filter(order -> order.status() == OrderStatus.PAID)
                .anyMatch(order -> order.containsProduct(productId));
    }

    Order orderForCurrentUser(OrderId orderId) {
        Order order = findOrder(orderId);
        authService.requireCurrentUser(order.customerId());
        return order;
    }

    private Order findOrder(OrderId orderId) {
        Order order = ordersById.get(orderId);
        if (order == null) {
            throw new OrderNotFoundException("سفارش موردنظر یافت نشد");
        }
        return order;
    }

    /**
     * REQUIRES: همه اقلام سفارش همچنان فعال و به اندازه سفارش موجود باشند.
     * MODIFIES: سفارش، موجودی محصولات و سبد خرید کاربر.
     * EFFECTS: وضعیت سفارش «پرداخت‌شده» می‌شود، موجودی محصولات به اندازه اقلام
     * کاهش و فروش آن‌ها ثبت می‌شود و فقط تعدادهای خریداری‌شده از سبد کسر می‌شود.
     */
    void markOrderPaid(OrderId orderId) {
        Order order = findOrder(orderId);
        ensureOrderIsFulfillable(orderId);
        order.orderLines().forEach(this::fulfillLine);
        ordersById.put(orderId, order.withPaidStatus());
        cartService.removePurchasedItems(order.customerId(), order.orderLines());
    }

    /**
     * MODIFIES: سفارش.
     * EFFECTS: وضعیت سفارش «پرداخت ناموفق» می‌شود تا پرداخت مجدد امکان‌پذیر باشد.
     */
    void markOrderPaymentFailed(OrderId orderId) {
        Order order = findOrder(orderId);
        ordersById.put(orderId, order.withFailedPaymentStatus());
    }

    /**
     * Checks the full order before charging or changing any stock, preventing partial fulfilment.
     * Pending orders use their immutable quantities, even if the cart has since changed.
     */
    void ensureOrderIsFulfillable(OrderId orderId) {
        Order order = findOrder(orderId);
        if (!order.isPayable()) {
            throw new IllegalStateException("این سفارش قابل پرداخت مجدد نیست");
        }
        for (OrderLine line : order.orderLines()) {
            Product product = productService.findStoredProduct(line.productId());
            if (!product.isActive() || !product.hasSufficientStock(line.quantity())) {
                throw new InsufficientStockException(
                        "موجودی کافی یا وضعیت فعال برای محصول «" + product.name() + "» وجود ندارد");
            }
        }
    }

    private void validateCartIsStillPurchasable(Cart cart) {
        for (CartLine line : cart.lines()) {
            Product product = productService.findStoredProduct(line.product().id());
            if (!product.isActive()) {
                throw new InsufficientStockException(
                        "محصول «" + product.name() + "» دیگر فعال نیست و قابل خرید نیست");
            }
            if (!product.hasSufficientStock(line.quantity())) {
                throw new InsufficientStockException(
                        "موجودی محصول «" + product.name() + "» کافی نیست؛ موجودی فعلی: "
                                + product.stock());
            }
        }
    }

    private List<OrderLine> buildOrderLines(Cart cart) {
        List<OrderLine> orderLines = new ArrayList<>();
        for (CartLine line : cart.lines()) {
            orderLines.add(OrderLine.from(line));
        }
        return orderLines;
    }

    private void fulfillLine(OrderLine line) {
        Product product = productService.findStoredProduct(line.productId());
        product.fulfillSale(line.quantity());
    }
}
