package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;

/** Har bir ilovaning kunlik limitini telefon xotirasida saqlaydi. */
public class LimitStore {

    /** Limit qo'yilmaganini bildiradi. */
    static final int NO_LIMIT = 0;

    private final SharedPreferences prefs;

    LimitStore(Context context) {
        prefs = context.getSharedPreferences("limits", Context.MODE_PRIVATE);
    }

    /** Limitni daqiqada qaytaradi, limit bo'lmasa NO_LIMIT. */
    int getLimit(String packageName) {
        return prefs.getInt(packageName, NO_LIMIT);
    }

    void setLimit(String packageName, int minutes) {
        if (minutes == NO_LIMIT) {
            prefs.edit().remove(packageName).apply();
        } else {
            prefs.edit().putInt(packageName, minutes).apply();
        }
    }
}
