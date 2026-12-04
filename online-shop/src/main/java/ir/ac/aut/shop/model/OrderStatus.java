package ir.ac.aut.shop.model;

public enum OrderStatus {
    AWAITING_PAYMENT("در انتظار پرداخت"),
    PAID("پرداخت‌شده"),
    PAYMENT_FAILED("پرداخت ناموفق");

    private final String displayName;

    OrderStatus(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
