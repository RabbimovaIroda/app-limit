package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.function.IntSupplier;

/**
 * Har bir ilovaning kunlik limitini telefon xotirasida saqlaydi.
 * Limitni oshirish yoki olib tashlash "kutilayotgan" bo'lib turadi va ertasi kuni kuchga kiradi.
 */
public class LimitStore {

    /** Limit qo'yilmaganini bildiradi. */
    static final int NO_LIMIT = 0;

    // Kutilayotgan limit va u kuchga kiradigan kun shu kalitlar bilan saqlanadi.
    private static final String PENDING = "pending/";
    private static final String PENDING_DAY = "pendingDay/";

    private final SharedPreferences prefs;
    // Bugungi kunni beradi. Testlarda "ertaga"ni sinash uchun soxta kun beriladi.
    private final IntSupplier today;
    private final IntSupplier tomorrow;

    LimitStore(Context context) {
        this(context, "limits", LimitRules::today, LimitRules::tomorrow);
    }

    LimitStore(Context context, String fileName, IntSupplier today, IntSupplier tomorrow) {
        prefs = context.getSharedPreferences(fileName, Context.MODE_PRIVATE);
        this.today = today;
        this.tomorrow = tomorrow;
    }

    /** Bugun amal qilayotgan limitni daqiqada qaytaradi, limit bo'lmasa NO_LIMIT. */
    int getLimit(String packageName) {
        applyPendingIfDue(packageName);
        return prefs.getInt(packageName, NO_LIMIT);
    }

    boolean hasPending(String packageName) {
        applyPendingIfDue(packageName);
        return prefs.contains(PENDING + packageName);
    }

    /** Ertadan kuchga kiradigan limit. Faqat hasPending() true bo'lsa ma'noli. */
    int getPendingLimit(String packageName) {
        return prefs.getInt(PENDING + packageName, NO_LIMIT);
    }

    /**
     * Foydalanuvchi tanlagan limitni saqlaydi.
     * Darhol kuchga kirsa true, ertadan kuchga kirsa false qaytaradi.
     */
    boolean requestLimit(String packageName, int minutes) {
        int current = getLimit(packageName);
        SharedPreferences.Editor editor = prefs.edit();
        boolean now = LimitRules.appliesNow(current, minutes);
        if (now) {
            putLimit(editor, packageName, minutes);
            clearPending(editor, packageName); // Qattiqroq limit eski rejani bekor qiladi.
        } else {
            editor.putInt(PENDING + packageName, minutes);
            editor.putInt(PENDING_DAY + packageName, tomorrow.getAsInt());
        }
        editor.apply();
        return now;
    }

    /** Kutilayotgan limit kuni kelgan bo'lsa, uni asosiy limitga aylantiradi. */
    private void applyPendingIfDue(String packageName) {
        if (!prefs.contains(PENDING + packageName)
                || today.getAsInt() < prefs.getInt(PENDING_DAY + packageName, 0)) {
            return;
        }
        SharedPreferences.Editor editor = prefs.edit();
        putLimit(editor, packageName, getPendingLimit(packageName));
        clearPending(editor, packageName);
        editor.apply();
    }

    private static void putLimit(SharedPreferences.Editor editor, String packageName, int minutes) {
        if (minutes == NO_LIMIT) {
            editor.remove(packageName);
        } else {
            editor.putInt(packageName, minutes);
        }
    }

    private static void clearPending(SharedPreferences.Editor editor, String packageName) {
        editor.remove(PENDING + packageName).remove(PENDING_DAY + packageName);
    }
}
