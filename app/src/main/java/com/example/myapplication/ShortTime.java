package com.example.myapplication;

import android.content.Context;

import java.util.concurrent.TimeUnit;

/** Qisqa vaqt yozuvi: "2 s 10 d" yoki "45 d". Ekranning tepasidagi kichik nishon uchun. */
class ShortTime {

    /** Qolgan vaqtni daqiqaga yuqoriga yaxlitlaydi: 30 soniya qolsa ham "1 d" ko'rinadi. */
    static long minutesRoundedUp(long millis) {
        long minute = TimeUnit.MINUTES.toMillis(1);
        return (Math.max(0, millis) + minute - 1) / minute;
    }

    static String format(Context context, long millis) {
        long minutes = minutesRoundedUp(millis);
        if (minutes < 60) {
            return context.getString(R.string.time_short_m, minutes);
        }
        return context.getString(R.string.time_short_hm, minutes / 60, minutes % 60);
    }
}
