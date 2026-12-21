package com.example.myapplication;

import android.app.AppOpsManager;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.os.Process;

import java.util.Calendar;
import java.util.Collections;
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
        long dayStart = startOfDay(now);
        UsageStatsManager manager = context.getSystemService(UsageStatsManager.class);
        UsageEvents events = manager.queryEvents(dayStart - LOOK_BACK, now);
        if (events == null) { // Masalan, telefon hali qulfdan ochilmagan.
            return new DayUsage(Collections.emptyMap(), Collections.emptySet());
        }

        UsageCalculator calculator = new UsageCalculator(dayStart);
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
        return calculator.finish(now);
    }

    /** Bugungi kun boshlangan vaqt (00:00). */
    private static long startOfDay(long now) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(now);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }
}
