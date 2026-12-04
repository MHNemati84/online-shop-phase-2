package ir.ac.aut.shop.service;

import ir.ac.aut.shop.model.Password;
import ir.ac.aut.shop.model.User;
import ir.ac.aut.shop.model.UserId;
import ir.ac.aut.shop.model.UserRole;
import ir.ac.aut.shop.service.exception.InvalidCredentialsException;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * سرویس احراز هویت؛ نشست جاری (کاربر واردشده) را نگه می‌دارد.
 */
public class AuthService {

    private final UserService userService;
    private final Map<UserId, Password> recoveryCodesByUserId = new HashMap<>();

    public AuthService(UserService userService) {
        this.userService = userService;
    }

    /**
     * REQUIRES: ایمیل/موبایل و رمز عبور خالی نباشند.
     * EFFECTS: در صورت صحت اطلاعات، کاربر وارد حساب می‌شود و برگردانده می‌شود؛
     * در غیر این صورت خطای مناسب پرتاب و نشست قبلی پاک می‌شود.
     */
    public User login(String identifier, String plainPassword) {
        // A rejected login must not leave an earlier authenticated session active.
        userService.setCurrentUserId(null);
        if (identifier == null || identifier.isBlank()
                || plainPassword == null || plainPassword.isBlank()) {
            throw new IllegalArgumentException(
                    "ایمیل/شماره موبایل و رمز عبور نمی‌توانند خالی باشند");
        }
        User user = userService.userByIdentifier(identifier);
        if (!user.passwordMatches(plainPassword)) {
            throw new InvalidCredentialsException("رمز عبور واردشده صحیح نیست");
        }
        userService.setCurrentUserId(user.id());
        return user.profileSnapshot();
    }

    /**
     * MODIFIES: نشست جاری.
     * EFFECTS: کاربر از حساب خارج می‌شود و دسترسی به بخش‌های مخصوص کاربران قطع می‌شود.
     */
    public void logout() {
        userService.setCurrentUserId(null);
    }

    /**
     * EFFECTS: کاربر واردشده را برمی‌گرداند؛ اگر کسی وارد نشده باشد خالی است.
     */
    public Optional<User> currentUser() {
        return userService.findUser(userService.currentUserId()).map(User::profileSnapshot);
    }

    /** Rejects a missing session or a session belonging to another account. */
    void requireCurrentUser(UserId userId) {
        userService.requireCurrentUser(userId);
    }

    /** Rejects operations that require an authenticated administrator. */
    void requireAdmin() {
        User user = userService.findUser(userService.currentUserId()).orElse(null);
        if (user == null || user.role() != UserRole.ADMIN) {
            throw new IllegalStateException("این عملیات فقط برای مدیر مجاز است");
        }
    }

    /**
     * REQUIRES: شناسه ثبت‌شده و کد بازیابی محرمانه صحیح باشند.
     * MODIFIES: رمز حساب و نشست جاری متعلق به همان حساب.
     * EFFECTS: رمز جایگزین می‌شود؛ کد بازیابی نادرست هیچ تغییری ایجاد نمی‌کند.
     */
    public void resetPassword(String identifier, String recoveryCode, String newPlainTextPassword) {
        User user = userService.userByIdentifier(identifier);
        Password verifier = recoveryCodesByUserId.get(user.id());
        if (verifier == null || !verifier.matches(recoveryCode)) {
            throw new InvalidCredentialsException("کد بازیابی معتبر نیست");
        }
        user.changePassword(Password.fromPlainText(newPlainTextPassword));
        if (user.id().equals(userService.currentUserId())) {
            logout();
        }
    }

    /**
     * Issues a customer's recovery code once after verifying their password.
     * The returned code is the only plaintext copy.
     */
    public String createRecoveryCode(UserId userId, String plainPassword) {
        User user = userService.requireUser(userId);
        if (user.role() != UserRole.CUSTOMER || !user.passwordMatches(plainPassword)) {
            throw new InvalidCredentialsException("صدور کد بازیابی برای این حساب مجاز نیست");
        }
        if (recoveryCodesByUserId.containsKey(userId)) {
            throw new IllegalStateException("کد بازیابی قبلاً صادر شده است");
        }
        String recoveryCode = UUID.randomUUID().toString();
        recoveryCodesByUserId.put(userId, Password.fromPlainText(recoveryCode));
        return recoveryCode;
    }
}
