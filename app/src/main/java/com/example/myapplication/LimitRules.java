package com.example.myapplication;

import java.util.Calendar;

/** Limit qachon kuchga kirishi haqidagi qoidalar. Android'siz test qilinadi. */
class LimitRules {

    /** Yangi limit darhol kuchga kiradimi (qattiqroq bo'lsa), yoki ertadanmi? */
    static boolean appliesNow(int current, int requested) {
        if (requested == LimitStore.NO_LIMIT) {
            return current == LimitStore.NO_LIMIT; // Limitni olib tashlash ertadan.
        }
        return current == LimitStore.NO_LIMIT || requested <= current;
    }

    /** Kunni son ko'rinishida beradi, masalan 2026-12-22 -> 20261222. */
    static int dayKey(Calendar calendar) {
        return calendar.get(Calendar.YEAR) * 10000
                + (calendar.get(Calendar.MONTH) + 1) * 100
                + calendar.get(Calendar.DAY_OF_MONTH);
    }

    /** Yarim tungacha (limit yangilanguncha) necha daqiqa qolgani, yuqoriga yaxlitlangan. */
    static long minutesUntilMidnight(Calendar now) {
        Calendar midnight = (Calendar) now.clone(); // Asl vaqtni buzmaslik uchun nusxa.
        midnight.add(Calendar.DAY_OF_MONTH, 1);
        midnight.set(Calendar.HOUR_OF_DAY, 0);
        midnight.set(Calendar.MINUTE, 0);
        midnight.set(Calendar.SECOND, 0);
        midnight.set(Calendar.MILLISECOND, 0);
        long millis = midnight.getTimeInMillis() - now.getTimeInMillis();
        // 30 soniya qolsa ham "0 daqiqa" emas, "1 daqiqa" deb ko'rsatamiz.
        return (millis + 59_999) / 60_000;
    }

    static int today() {
        return dayKey(Calendar.getInstance());
    }

    static int tomorrow() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        return dayKey(calendar);
    }
}
