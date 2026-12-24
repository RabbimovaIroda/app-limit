package com.example.myapplication;

import android.content.Context;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/** Qoidalar haqidagi matnlar: "09:00", "Du–Ju", "Ertaga 09:00 da boshlanadi". */
class RuleText {

    /** Ekranda ko'rsatish tartibi: dushanbadan yakshanbagacha. */
    static final int[] WEEK_ORDER = {Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY,
            Calendar.THURSDAY, Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY};

    static String time(int minuteOfDay) {
        return String.format(Locale.ROOT, "%02d:%02d", minuteOfDay / 60, minuteOfDay % 60);
    }

    static String time(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        return time(c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE));
    }

    static String days(Context context, int days) {
        if ((days & BlockRule.EVERY_DAY) == BlockRule.EVERY_DAY) {
            return context.getString(R.string.rule_every_day);
        }
        if (days == BlockRule.WEEKDAYS) {
            return context.getString(R.string.rule_weekdays);
        }
        if (days == ((1 << Calendar.SATURDAY) | (1 << Calendar.SUNDAY))) {
            return context.getString(R.string.rule_weekend);
        }
        String[] names = context.getResources().getStringArray(R.array.weekdays_short);
        List<String> parts = new ArrayList<>();
        for (int day : WEEK_ORDER) {
            if ((days & (1 << day)) != 0) {
                parts.add(names[day - 1]);
            }
        }
        return String.join(", ", parts);
    }

    /** "Bugun", "Ertaga" yoki hafta kuni nomi. */
    static String dayName(Context context, long millis) {
        Calendar today = Calendar.getInstance();
        Calendar day = Calendar.getInstance();
        day.setTimeInMillis(millis);
        int diff = LimitRules.dayKey(day) == LimitRules.dayKey(today) ? 0 : -1;
        today.add(Calendar.DAY_OF_MONTH, 1);
        if (LimitRules.dayKey(day) == LimitRules.dayKey(today)) {
            diff = 1;
        }
        if (diff == 0) {
            return context.getString(R.string.today);
        }
        if (diff == 1) {
            return context.getString(R.string.tomorrow);
        }
        return context.getResources().getStringArray(R.array.weekdays)[day.get(Calendar.DAY_OF_WEEK) - 1];
    }
}
