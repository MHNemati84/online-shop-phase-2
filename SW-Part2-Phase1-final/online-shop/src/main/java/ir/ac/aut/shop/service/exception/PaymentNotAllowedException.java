package ir.ac.aut.shop.service.exception;

public class PaymentNotAllowedException extends ShopException {

    public PaymentNotAllowedException(String message) {
        super(message);
    }
}
