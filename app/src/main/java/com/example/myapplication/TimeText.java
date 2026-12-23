package com.example.myapplication;

import android.content.Context;

/** Daqiqalarni o'qishga qulay matnga aylantiradi: "1 soat 15 daqiqa" yoki "15 daqiqa". */
class TimeText {

    static String format(Context context, long totalMinutes) {
        long hours = totalMinutes / 60;    // 75 / 60 = 1  (butun bo'lish)
        long minutes = totalMinutes % 60;  // 75 % 60 = 15 (qoldiq)
        return hours > 0
                ? context.getString(R.string.hours_minutes, hours, minutes)
                : context.getString(R.string.limit_minutes, minutes);
    }
}
