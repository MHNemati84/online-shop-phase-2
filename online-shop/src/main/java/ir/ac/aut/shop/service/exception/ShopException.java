package ir.ac.aut.shop.service.exception;

/**
 * superclass مشترک خطاهای کسب‌وکار فروشگاه؛ لایه CLI این خطاها را
 * به پیام مناسب برای کاربر تبدیل می‌کند.
 */
public class ShopException extends RuntimeException {

    public ShopException(String message) {
        super(message);
    }
}
