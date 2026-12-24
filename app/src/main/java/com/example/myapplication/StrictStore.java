package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;

import java.security.SecureRandom;

/** Strict Mode sozlamalari telefonning o'zida (SharedPreferences). */
class StrictStore {

    private static final String FILE = "strict";
    private static final String ENABLED = "enabled";
    private static final String METHOD = "method";
    private static final String SALT = "salt";
    private static final String PIN_HASH = "pinHash";
    private static final String READY_AT = "readyAt";
    private static final String FAILED = "failed";
    private static final String LOCKED_UNTIL = "lockedUntil";

    private final SharedPreferences prefs;

    StrictStore(Context context) {
        prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    boolean isEnabled() {
        return prefs.getBoolean(ENABLED, false);
    }

    StrictPolicy.Method getMethod() {
        return "PIN".equals(prefs.getString(METHOD, "WAIT"))
                ? StrictPolicy.Method.PIN : StrictPolicy.Method.WAIT;
    }

    void enableWithWait() {
        prefs.edit().putBoolean(ENABLED, true).putString(METHOD, "WAIT")
                .remove(PIN_HASH).remove(SALT).remove(READY_AT).apply();
    }

    void enableWithPin(String pin) {
        byte[] random = new byte[16];
        new SecureRandom().nextBytes(random);
        StringBuilder salt = new StringBuilder();
        for (byte b : random) {
            salt.append(String.format("%02x", b));
        }
        prefs.edit().putBoolean(ENABLED, true).putString(METHOD, "PIN")
                .putString(SALT, salt.toString())
                .putString(PIN_HASH, StrictPolicy.hash(pin, salt.toString()))
                .remove(READY_AT).remove(FAILED).remove(LOCKED_UNTIL).apply();
    }

    void disable() {
        prefs.edit().clear().apply();
    }

    /** PIN to'g'rimi. Noto'g'ri urinishlarni sanaydi va kerak bo'lsa qisqa qulf qo'yadi. */
    boolean checkPin(String pin, long now) {
        String expected = prefs.getString(PIN_HASH, null);
        if (expected != null && expected.equals(StrictPolicy.hash(pin, prefs.getString(SALT, "")))) {
            prefs.edit().remove(FAILED).remove(LOCKED_UNTIL).apply();
            return true;
        }
        int failed = prefs.getInt(FAILED, 0) + 1;
        long lockedUntil = StrictPolicy.lockoutAfterFailure(failed, now);
        prefs.edit().putInt(FAILED, lockedUntil > 0 ? 0 : failed)
                .putLong(LOCKED_UNTIL, lockedUntil).apply();
        return false;
    }

    long getLockedUntil() {
        return prefs.getLong(LOCKED_UNTIL, 0);
    }

    long getReadyAt() {
        return prefs.getLong(READY_AT, 0);
    }

    void requestUnlock(long now, long wait) {
        prefs.edit().putLong(READY_AT, now + wait).apply();
    }

    void cancelRequest() {
        prefs.edit().remove(READY_AT).apply();
    }

    StrictPolicy.WaitState waitState(long now) {
        return StrictPolicy.waitState(getReadyAt(), now);
    }
}
