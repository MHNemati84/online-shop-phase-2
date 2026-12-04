package ir.ac.aut.shop.model;

public enum UserRole {
    CUSTOMER("مشتری"),
    ADMIN("مدیر");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
