package ir.ac.aut.shop.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Immutable password verifier. Stores only a uniquely salted PBKDF2-HMAC-SHA256
 * value, not the clear-text password. Appropriate for this educational in-memory app.
 */
public record Password(String hashedValue) {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 120_000;
    private static final int SALT_LENGTH = 16;
    private static final int KEY_LENGTH_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    public Password {
        if (hashedValue == null
                || !hashedValue.matches("pbkdf2\\$[0-9]+\\$[A-Za-z0-9+/=]+\\$[A-Za-z0-9+/=]+")) {
            throw new IllegalArgumentException("فرمت هش رمز عبور معتبر نیست");
        }
    }

    /** EFFECTS: a fresh random salt is used for every password. */
    public static Password fromPlainText(String plainText) {
        if (plainText == null || plainText.isBlank()) {
            throw new IllegalArgumentException("رمز عبور نمی‌تواند خالی باشد");
        }
        byte[] salt = new byte[SALT_LENGTH];
        RANDOM.nextBytes(salt);
        byte[] hash = deriveKey(plainText, salt, ITERATIONS);
        return new Password("pbkdf2$" + ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash));
    }

    /** EFFECTS: compare password verifiers using a constant-time byte comparison. */
    public boolean matches(String plainText) {
        if (plainText == null) {
            return false;
        }
        String[] parts = hashedValue.split("\\$", -1);
        int iterations = Integer.parseInt(parts[1]);
        byte[] salt = Base64.getDecoder().decode(parts[2]);
        byte[] actual = Base64.getDecoder().decode(parts[3]);
        byte[] entered = deriveKey(plainText, salt, iterations);
        return MessageDigest.isEqual(actual, entered);
    }

    private static byte[] deriveKey(String password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, KEY_LENGTH_BITS);
        try {
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } catch (Exception exception) {
            throw new IllegalStateException("امکان هش کردن رمز عبور وجود ندارد", exception);
        } finally {
            spec.clearPassword();
        }
    }
}
