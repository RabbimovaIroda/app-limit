package com.example.myapplication;

import java.util.concurrent.TimeUnit;

/** Statistika hisob-kitoblari. Android'ga bog'liq emas, shuning uchun test qilinadi. */
class StatsMath {

    /**
     * Kunlik o'rtacha. Ma'lumot bor birinchi kundan boshlab hisoblanadi: telefon tarixi
     * qisqa bo'lsa, bo'sh kunlar o'rtachani noto'g'ri kamaytirmasin.
     */
    static long averageMinutes(long[] minutes) {
        int first = 0;
        while (first < minutes.length && minutes[first] == 0) {
            first++;
        }
        if (first == minutes.length) {
            return 0; // Umuman ma'lumot yo'q.
        }
        long total = 0;
        for (int i = first; i < minutes.length; i++) {
            total += minutes[i];
        }
        return total / (minutes.length - first);
    }

    /**
     * Millisekundlarni daqiqaga aylantiradi, lekin yig'indisi jamining daqiqasiga teng bo'ladi.
     * Masalan, 3 ta kategoriya 40 soniyadan: alohida yaxlitlansa 0+0+0, jami esa 2 daqiqa.
     * Qoldiq eng katta "qoldig'i" bor bo'laklarga beriladi.
     */
    static long[] splitMinutes(long[] millis) {
        long minute = TimeUnit.MINUTES.toMillis(1);
        long total = 0;
        long[] result = new long[millis.length];
        for (int i = 0; i < millis.length; i++) {
            total += millis[i];
            result[i] = millis[i] / minute;
        }
        long missing = total / minute;
        for (long part : result) {
            missing -= part;
        }
        boolean[] used = new boolean[millis.length];
        for (; missing > 0; missing--) {
            int best = -1;
            for (int i = 0; i < millis.length; i++) {
                if (!used[i] && (best < 0 || millis[i] % minute > millis[best] % minute)) {
                    best = i;
                }
            }
            used[best] = true;
            result[best]++;
        }
        return result;
    }

    /** O'tgan haftaga nisbatan necha foiz o'zgargan. O'tgan haftada ma'lumot bo'lmasa null. */
    static Integer percentChange(long previous, long current) {
        if (previous <= 0) {
            return null;
        }
        return Math.round((current - previous) * 100f / previous);
    }
}
