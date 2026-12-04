package ir.ac.aut.shop.model;

/**
 * شیء مقداری امتیاز؛ فقط مقدار صحیح بین ۱ تا ۵ مجاز است.
 */
public record Rating(int stars) {

    public static final int MIN_RATING = 1;
    public static final int MAX_RATING = 5;

    public Rating {
        if (stars < MIN_RATING || stars > MAX_RATING) {
            throw new IllegalArgumentException("امتیاز باید بین ۱ تا ۵ باشد");
        }
    }
}
