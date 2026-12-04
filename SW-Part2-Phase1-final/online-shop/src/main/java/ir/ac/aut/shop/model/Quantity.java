package ir.ac.aut.shop.model;

/**
 * شیء مقداری تعداد؛ همیشه مثبت.
 */
public record Quantity(int value) {

    public Quantity {
        if (value <= 0) {
            throw new IllegalArgumentException("تعداد باید حداقل ۱ باشد");
        }
    }

    public Quantity add(Quantity other) {
        try {
            return new Quantity(Math.addExact(value, other.value));
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("تعداد محصولات بیش از حد مجاز است", exception);
        }
    }
}
