package com.example.myapplication;

import android.content.Context;

import java.util.Calendar;

/** Kun nomlari: diagramma ostidagi qisqa nom va "Bugun, 23-dekabr" kabi sarlavha. */
class DayNames {

    private static Calendar calendar(long dayStart) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(dayStart);
        return calendar;
    }

    /** Diagramma ostidagi nom: oxirgi kun "Bugun", qolganlari "Du", "Se"... */
    static String shortLabel(Context context, long dayStart, int daysAgo) {
        if (daysAgo == 0) {
            return context.getString(R.string.today);
        }
        String[] names = context.getResources().getStringArray(R.array.weekdays_short);
        return names[calendar(dayStart).get(Calendar.DAY_OF_WEEK) - 1];
    }

    /** "Bugun", "Kecha" yoki hafta kunining to'liq nomi. */
    static String fullName(Context context, long dayStart, int daysAgo) {
        if (daysAgo == 0) {
            return context.getString(R.string.today);
        }
        if (daysAgo == 1) {
            return context.getString(R.string.yesterday);
        }
        String[] names = context.getResources().getStringArray(R.array.weekdays);
        return names[calendar(dayStart).get(Calendar.DAY_OF_WEEK) - 1];
    }

    /** "Bugun, 23-dekabr" */
    static String title(Context context, long dayStart, int daysAgo) {
        Calendar date = calendar(dayStart);
        String[] months = context.getResources().getStringArray(R.array.months);
        return context.getString(R.string.day_title, fullName(context, dayStart, daysAgo),
                date.get(Calendar.DAY_OF_MONTH), months[date.get(Calendar.MONTH)]);
    }
}
