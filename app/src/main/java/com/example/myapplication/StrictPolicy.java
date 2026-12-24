package com.example.myapplication;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.TimeUnit;

/**
 * Strict Mode qoidalari (Android'ga bog'liq emas, shuning uchun testlanadi).
 * Himoyalangan amal (masalan, bloklashni to'xtatish) uchun ikki yo'l bor:
 * PIN kod yoki "kutish": so'rov yuboriladi, 5 daqiqadan keyin 5 daqiqa davomida
 * amallar ochiq bo'ladi. Shu vaqt ichida qaror o'zgarib qolishi mumkin - maqsad ham shu.
 */
class StrictPolicy {

    enum Method { PIN, WAIT }

    /** Kutish holati: so'rov yo'q, kutilmoqda, ochiq. */
    enum WaitState { NONE, PENDING, OPEN }

    static final long WAIT = TimeUnit.MINUTES.toMillis(5);
    static final long OPEN_WINDOW = TimeUnit.MINUTES.toMillis(5);
    /** PIN unutilsa: uzoqroq kutish. */
    static final long FORGOT_PIN_WAIT = TimeUnit.MINUTES.toMillis(30);
    static final int MAX_ATTEMPTS = 5;
    static final long LOCKOUT = TimeUnit.MINUTES.toMillis(1);

    /** {@code readyAt} - kutish tugaydigan payt (0 - so'rov yo'q). */
    static WaitState waitState(long readyAt, long now) {
        if (readyAt <= 0 || now >= readyAt + OPEN_WINDOW) {
            return WaitState.NONE;
        }
        return now < readyAt ? WaitState.PENDING : WaitState.OPEN;
    }

    /** PIN: 4-6 ta raqam. */
    static boolean isValidPin(String pin) {
        return pin != null && pin.matches("\\d{4,6}");
    }

    /** PIN o'zi saqlanmaydi, faqat "tuz" qo'shilgan xeshi. */
    static String hash(String pin, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest((salt + ":" + pin).getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Noto'g'ri urinishdan keyin: qulf qachongacha (0 - qulf yo'q). */
    static long lockoutAfterFailure(int failedAttempts, long now) {
        return failedAttempts >= MAX_ATTEMPTS ? now + LOCKOUT : 0;
    }
}
