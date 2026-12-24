package com.example.myapplication;

import java.util.Calendar;
import java.util.HashSet;
import java.util.Set;

/**
 * Bitta qoida: jadval ("09:00-17:00, Du-Ju") yoki ochish soni limiti ("kuniga 5 marta").
 * Vaqt hisoblari shu yerda, Android'ga bog'liq emas, shuning uchun test qilinadi.
 */
class BlockRule {

    enum Type { SCHEDULE, OPEN_LIMIT }

    /** Hafta kunlari: bit raqami {@link Calendar#DAY_OF_WEEK} (1 = yakshanba). */
    static final int EVERY_DAY = 0b11111110;
    static final int WEEKDAYS = (1 << Calendar.MONDAY) | (1 << Calendar.TUESDAY)
            | (1 << Calendar.WEDNESDAY) | (1 << Calendar.THURSDAY) | (1 << Calendar.FRIDAY);

    String id;
    String name;
    String icon;              // Emoji, masalan "🎯"
    Type type = Type.SCHEDULE;
    Set<String> apps = new HashSet<>();
    boolean enabled = true;
    long pausedUntil;         // Shu vaqtgacha vaqtincha o'chirilgan (0 - yo'q)
    int days = EVERY_DAY;
    int startMinute = 9 * 60; // Kun boshidan daqiqa: 540 = 09:00
    int endMinute = 17 * 60;  // Boshlanishdan kichik bo'lsa - yarim tundan o'tadi
    int maxOpens = 5;

    boolean isOn(int dayOfWeek) {
        return (days & (1 << dayOfWeek)) != 0;
    }

    /** Qoida hozir ishlaydimi: yoqilgan va vaqtincha to'xtatilmagan. */
    boolean isWorking(long now) {
        return enabled && pausedUntil <= now && !apps.isEmpty();
    }

    private static int minuteOfDay(Calendar time) {
        return time.get(Calendar.HOUR_OF_DAY) * 60 + time.get(Calendar.MINUTE);
    }

    private static int previousDay(int dayOfWeek) {
        return dayOfWeek == Calendar.SUNDAY ? Calendar.SATURDAY : dayOfWeek - 1;
    }

    /** Jadval shu paytda faolmi (yoqilgan-o'chirilganini hisobga olmaydi). */
    boolean isScheduleActiveAt(Calendar time) {
        int day = time.get(Calendar.DAY_OF_WEEK);
        int minute = minuteOfDay(time);
        if (startMinute == endMinute) { // Butun kun
            return isOn(day);
        }
        if (startMinute < endMinute) {
            return isOn(day) && minute >= startMinute && minute < endMinute;
        }
        // Yarim tundan o'tadigan jadval: 23:00-07:00.
        return (isOn(day) && minute >= startMinute) || (isOn(previousDay(day)) && minute < endMinute);
    }

    /** Jadval hozir ishlab, {@code pkg}ni to'syaptimi? */
    boolean scheduleBlocks(String pkg, Calendar now) {
        return type == Type.SCHEDULE && isWorking(now.getTimeInMillis())
                && apps.contains(pkg) && isScheduleActiveAt(now);
    }

    private static long at(Calendar day, int dayOffset, int minute) {
        Calendar c = (Calendar) day.clone();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        c.add(Calendar.DAY_OF_MONTH, dayOffset);
        c.add(Calendar.MINUTE, minute);
        return c.getTimeInMillis();
    }

    /** Faol jadval qachon tugaydi (millisekund). Faol bo'lmasa -1. */
    long activeUntil(Calendar now) {
        if (!isScheduleActiveAt(now)) {
            return -1;
        }
        if (startMinute == endMinute) {
            return at(now, 1, 0); // Butun kun: yarim tungacha
        }
        boolean overnightAndEvening = startMinute > endMinute && minuteOfDay(now) >= startMinute;
        return at(now, overnightAndEvening ? 1 : 0, endMinute);
    }

    /** Jadval keyingi safar qachon boshlanadi (millisekund). Hech qachon bo'lmasa -1. */
    long nextStart(Calendar now) {
        long nowMillis = now.getTimeInMillis();
        for (int offset = 0; offset <= 7; offset++) {
            Calendar day = (Calendar) now.clone();
            day.add(Calendar.DAY_OF_MONTH, offset);
            long start = at(now, offset, startMinute == endMinute ? 0 : startMinute);
            if (isOn(day.get(Calendar.DAY_OF_WEEK)) && start > nowMillis) {
                return start;
            }
        }
        return -1;
    }

    /**
     * Holat o'zgaradigan eng yaqin payt: boshlanish yoki tugash. Fondagi xizmat va
     * "budilnik" shu vaqtda qayta tekshiradi. Bo'lmasa -1.
     */
    long nextBoundary(Calendar now) {
        long end = activeUntil(now);
        long start = nextStart(now);
        if (end < 0) {
            return start;
        }
        return start < 0 ? end : Math.min(start, end);
    }

    /** Ochish soni limiti bugun ishlaydimi (hafta kuni bo'yicha)? */
    boolean opensApplyOn(Calendar now) {
        return type == Type.OPEN_LIMIT && isWorking(now.getTimeInMillis())
                && isOn(now.get(Calendar.DAY_OF_WEEK));
    }
}
