package ir.ac.aut.shop.service;

import ir.ac.aut.shop.model.Cart;
import ir.ac.aut.shop.model.OrderLine;
import ir.ac.aut.shop.model.Product;
import ir.ac.aut.shop.model.ProductId;
import ir.ac.aut.shop.model.Quantity;
import ir.ac.aut.shop.model.UserId;
import ir.ac.aut.shop.service.exception.InsufficientStockException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * سرویس سبد خرید؛ برای هر کاربر یک سبد درون‌حافظه‌ای نگه می‌دارد.
 */
public class CartService {

    private final ProductService productService;
    private final AuthService authService;
    private final Map<UserId, Cart> cartsByOwnerId = new HashMap<>();

    public CartService(ProductService productService, AuthService authService) {
        this.productService = productService;
        this.authService = authService;
    }

    /**
     * REQUIRES: محصول موجود و فعال باشد و مجموع تعداد جدید و فعلی آن در سبد
     * از موجودی بیشتر نشود.
     * MODIFIES: سبد خرید کاربر.
     * EFFECTS: محصول به سبد افزوده یا تعداد آن افزایش می‌یابد.
     */
    public void addToCart(UserId ownerId, ProductId productId, Quantity quantity) {
        authService.requireCurrentUser(ownerId);
        Product product = productService.findStoredProduct(productId);
        if (!product.isPurchasable()) {
            throw new InsufficientStockException("این محصول فعال یا موجود نیست و قابل خرید نیست");
        }
        Cart cart = cartsByOwnerId.get(ownerId);
        if (cart == null) {
            cart = new Cart(ownerId);
            cart.addProduct(product, quantity);
            cartsByOwnerId.put(ownerId, cart);
        } else {
            cart.addProduct(product, quantity);
        }
    }

    /**
     * EFFECTS: نسخه مستقل سبد صاحب نشست را برمی‌گرداند؛ در صورت نبود، نتیجه خالی است.
     */
    public Cart viewCart(UserId ownerId) {
        authService.requireCurrentUser(ownerId);
        Cart cart = cartsByOwnerId.get(ownerId);
        return cart == null ? new Cart(ownerId) : cart.snapshot();
    }

    /**
     * REQUIRES: محصول در سبد باشد و تعداد جدید حداکثر برابر موجودی باشد.
     * MODIFIES: سبد خرید کاربر.
     * EFFECTS: تعداد قلم موردنظر تغییر می‌کند.
     */
    public void changeQuantity(UserId ownerId, ProductId productId, Quantity newQuantity) {
        if (newQuantity == null) {
            throw new IllegalArgumentException("تعداد جدید نمی‌تواند خالی باشد");
        }
        authService.requireCurrentUser(ownerId);
        Product product = productService.findStoredProduct(productId);
        if (!product.isActive() || !product.hasSufficientStock(newQuantity)) {
            throw new InsufficientStockException(
                    "تعداد درخواستی بیشتر از موجودی محصول است؛ موجودی: " + product.stock());
        }
        requireCart(ownerId).changeQuantity(productId, newQuantity);
    }

    /**
     * REQUIRES: محصول در سبد وجود داشته باشد.
     * MODIFIES: سبد خرید کاربر.
     * EFFECTS: محصول از سبد حذف می‌شود.
     */
    public void removeProduct(UserId ownerId, ProductId productId) {
        authService.requireCurrentUser(ownerId);
        Cart cart = requireCart(ownerId);
        if (cart.quantityOf(productId) == 0) {
            throw new IllegalArgumentException("این محصول در سبد خرید وجود ندارد");
        }
        cart.removeProduct(productId);
    }

    /**
     * MODIFIES: سبد خرید کاربر.
     * EFFECTS: تمام اقلام سبد حذف و مبلغ کل آن صفر می‌شود.
     */
    public void clearCart(UserId ownerId) {
        authService.requireCurrentUser(ownerId);
        cartsByOwnerId.remove(ownerId);
    }

    /** Remove only quantities included in the paid snapshot; later cart additions remain. */
    void removePurchasedItems(UserId ownerId, List<OrderLine> paidLines) {
        Cart cart = cartsByOwnerId.get(ownerId);
        if (cart == null) {
            return;
        }
        for (OrderLine line : paidLines) {
            int inCart = cart.quantityOf(line.productId());
            int remaining = inCart - line.quantity().value();
            if (remaining <= 0) {
                cart.removeProduct(line.productId());
            } else {
                // Stock changed after payment: the remainder may be larger than current stock.
                cart.retainQuantity(line.productId(), new Quantity(remaining));
            }
        }
    }

    private Cart requireCart(UserId ownerId) {
        Cart cart = cartsByOwnerId.get(ownerId);
        if (cart == null) {
            throw new IllegalArgumentException("این محصول در سبد خرید وجود ندارد");
        }
        return cart;
    }
}
