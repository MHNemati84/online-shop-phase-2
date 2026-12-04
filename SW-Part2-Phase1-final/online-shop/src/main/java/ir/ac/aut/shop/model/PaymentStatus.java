package ir.ac.aut.shop.model;

public enum PaymentStatus {
    SUCCESSFUL("موفق"),
    FAILED("ناموفق");

    private final String displayName;

    PaymentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
