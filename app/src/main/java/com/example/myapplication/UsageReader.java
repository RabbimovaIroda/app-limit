package com.example.myapplication;

import android.app.AppOpsManager;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.os.Process;

import java.util.Calendar;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/** Ilovalar bugun qancha ishlatilganini tizimdan o'qiydi. */
public class UsageReader {

    // Yarim tunda ochiq turgan ilovani ham topish uchun hodisalarni ertaroqdan o'qiymiz.
    private static final long LOOK_BACK = TimeUnit.HOURS.toMillis(12);

    private final Context context;

    UsageReader(Context context) {
        this.context = context.getApplicationContext();
    }

    /** Foydalanuvchi Sozlamalarda Usage Access ruxsatini yoqqanmi? */
    @SuppressWarnings("deprecation") // Yangi metod Android 10 dan past versiyalarda yo'q.
    boolean hasPermission() {
        AppOpsManager appOps = context.getSystemService(AppOpsManager.class);
        int mode = appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(), context.getPackageName());
        return mode == AppOpsManager.MODE_ALLOWED;
    }

    /** Ilovalarning bugungi vaqtini va hozir ochiq turganlarini qaytaradi. */
    DayUsage readToday() {
        long now = System.currentTimeMillis();
        long dayStart = startOfDay(now).getTimeInMillis();
        UsageCalculator calculator = new UsageCalculator(dayStart);
        if (!readEvents(calculator, dayStart - LOOK_BACK, now)) {
            return new DayUsage(Collections.emptyMap(), Collections.emptySet());
        }
        return calculator.finish(now);
    }

    /** Oxirgi {@code count} kunning hisobi, eskisidan bugungacha. */
    List<DayStats> readLastDays(int count) {
        long now = System.currentTimeMillis();
        long[] dayStarts = new long[count];
        Calendar day = startOfDay(now);
        for (int i = count - 1; i >= 0; i--) {
            dayStarts[i] = day.getTimeInMillis();
            day.add(Calendar.DAY_OF_MONTH, -1); // Soat o'zgaradigan kunlarda ham to'g'ri.
        }

        UsageCalculator calculator = new UsageCalculator(dayStarts);
        boolean ok = readEvents(calculator, dayStarts[0] - LOOK_BACK, now);
        List<Map<String, Long>> totals = ok ? calculator.finishDays(now) : null;

        List<DayStats> days = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            days.add(new DayStats(dayStarts[i],
                    totals == null ? Collections.emptyMap() : totals.get(i)));
        }
        return days;
    }

    /** Bitta kunning 24 soati: har bir soatda qaysi ilova qancha ishlatilgan. */
    List<DayStats> readHours(long dayStart) {
        long[] bounds = new long[25]; // 24 ta soat boshi va keyingi kunning boshi
        Calendar hour = Calendar.getInstance();
        for (int h = 0; h < 24; h++) {
            hour.setTimeInMillis(dayStart);
            hour.set(Calendar.HOUR_OF_DAY, h);
            bounds[h] = hour.getTimeInMillis();
        }
        hour.setTimeInMillis(dayStart);
        hour.add(Calendar.DAY_OF_MONTH, 1);
        bounds[24] = hour.getTimeInMillis();

        long end = Math.min(System.currentTimeMillis(), bounds[24]);
        UsageCalculator calculator = new UsageCalculator(bounds);
        boolean ok = readEvents(calculator, dayStart - LOOK_BACK, end);
        List<Map<String, Long>> totals = ok ? calculator.finishDays(end) : null;

        List<DayStats> hours = new ArrayList<>();
        for (int h = 0; h < 24; h++) {
            hours.add(new DayStats(bounds[h],
                    totals == null ? Collections.emptyMap() : totals.get(h)));
        }
        return hours;
    }

    /** Tizim jurnalidagi hodisalarni hisoblagichga beradi. Jurnal yopiq bo'lsa false. */
    private boolean readEvents(UsageCalculator calculator, long from, long to) {
        UsageStatsManager manager = context.getSystemService(UsageStatsManager.class);
        UsageEvents events = manager.queryEvents(from, to);
        if (events == null) { // Masalan, telefon hali qulfdan ochilmagan.
            return false;
        }

        UsageEvents.Event event = new UsageEvents.Event();
        while (events.getNextEvent(event)) {
            switch (event.getEventType()) {
                case UsageEvents.Event.ACTIVITY_RESUMED:
                    calculator.onOpened(event.getPackageName(), event.getClassName(),
                            event.getTimeStamp());
                    break;
                case UsageEvents.Event.ACTIVITY_PAUSED:
                case UsageEvents.Event.ACTIVITY_STOPPED:
                    calculator.onClosed(event.getPackageName(), event.getClassName(),
                            event.getTimeStamp());
                    break;
                case UsageEvents.Event.SCREEN_NON_INTERACTIVE:
                case UsageEvents.Event.DEVICE_SHUTDOWN:
                    calculator.onAllClosed(event.getTimeStamp());
                    break;
            }
        }
        return true;
    }

    /** Berilgan vaqtdagi kunning boshlanishi (00:00). */
    private static Calendar startOfDay(long now) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(now);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar;
    }
}
