package com.example.myapplication;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import java.util.Calendar;
import java.util.List;

/**
 * Jadval boshlanishi yoki tugashi paytiga "budilnik" qo'yadi. Budilnik jiringlaganda
 * fondagi xizmat ochiq ilovani qayta tekshiradi va keyingi budilnik qo'yiladi.
 * Telefon qayta yoqilganda yoki soat o'zgartirilganda ham qayta rejalashtiriladi.
 */
public class RuleAlarms extends BroadcastReceiver {

    /** Fondagi xizmatga "hozir tekshir" degan ichki xabar. */
    static final String ACTION_RECHECK = "com.example.myapplication.RECHECK";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        // Faqat o'z budilnigimiz (action yo'q) va tizimning kutilgan xabarlari.
        if (action != null && !Intent.ACTION_BOOT_COMPLETED.equals(action)
                && !Intent.ACTION_TIME_CHANGED.equals(action)
                && !Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                && !Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {
            return;
        }
        reschedule(context, new RuleStore(context).getAll());
        if (action != null) { // Qayta yoqilish yoki soat o'zgarishi: pomodoroni ham tiklaymiz.
            PomodoroAlarm.update(context, true);
        }
        context.sendBroadcast(new Intent(ACTION_RECHECK).setPackage(context.getPackageName()));
    }

    static void reschedule(Context context, List<BlockRule> rules) {
        AlarmManager alarms = context.getSystemService(AlarmManager.class);
        PendingIntent pending = PendingIntent.getBroadcast(context, 0,
                new Intent(context, RuleAlarms.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        long next = RuleEngine.nextBoundary(rules, Calendar.getInstance());
        if (next < 0) {
            alarms.cancel(pending);
            return;
        }
        // Aniq budilnik uchun alohida ruxsat kerak bo'lardi. Bu budilnik telefon uxlab
        // yotganda ham ishlaydi, lekin bir necha daqiqa kechikishi mumkin. Ilova ochiq
        // turganda fondagi xizmat o'zi aniq vaqtda tekshiradi.
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pending);
    }
}
