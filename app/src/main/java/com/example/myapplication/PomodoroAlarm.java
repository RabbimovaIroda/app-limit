package com.example.myapplication;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

/**
 * Pomodoro bosqichlari almashganda ishlaydigan budilnik. Ilova yopiq bo'lsa ham
 * tizim uni uyg'otadi: shu yerda bildirishnoma chiqadi va keyingi budilnik qo'yiladi.
 */
public class PomodoroAlarm extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        update(context, false);
        // Fokus qaytadan boshlangan bo'lsa, ochiq ilovani darhol yopish uchun.
        context.sendBroadcast(new Intent(RuleAlarms.ACTION_RECHECK).setPackage(context.getPackageName()));
    }

    private static PendingIntent pending(Context context) {
        return PendingIntent.getBroadcast(context, 1, new Intent(context, PomodoroAlarm.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /**
     * Holatni saqlangan vaqtlarga moslaydi: yangi bosqich bo'lsa xabar beradi, tugagan
     * bo'lsa yakunlaydi va keyingi budilnikni qo'yadi. Necha marta chaqirilsa ham xavfsiz.
     * {@code repost} - bildirishnoma yo'qolgan bo'lishi mumkin (masalan, qayta yoqilgandan keyin).
     */
    static synchronized void update(Context context, boolean repost) {
        BlockStore store = new BlockStore(context);
        AlarmManager alarms = context.getSystemService(AlarmManager.class);
        long now = System.currentTimeMillis();
        Pomodoro pomodoro = store.getPomodoro();
        if (pomodoro == null) {
            alarms.cancel(pending(context));
            return;
        }
        if (now >= pomodoro.end()) {
            store.finishPomodoro(pomodoro.end());
            alarms.cancel(pending(context));
            PomodoroNotifier.finished(context, pomodoro);
            return;
        }
        int index = pomodoro.phaseIndex(now);
        if (index < 0) {
            return;
        }
        if (repost || index != store.getNotifiedPhase()) {
            PomodoroNotifier.phase(context, pomodoro, index);
            store.setNotifiedPhase(index);
        }
        schedule(alarms, pomodoro.phaseEnd(index), pending(context));
    }

    /** Foydalanuvchi o'zi to'xtatganda. */
    static synchronized void stop(Context context) {
        new BlockStore(context).finishPomodoro(System.currentTimeMillis());
        context.getSystemService(AlarmManager.class).cancel(pending(context));
        PomodoroNotifier.cancel(context);
    }

    /**
     * Imkon bo'lsa aniq vaqtda (taymer uchun bu muhim). Aniq budilnik taqiqlangan
     * bo'lsa - oddiy budilnik: u bir necha daqiqa kechikishi mumkin.
     */
    private static void schedule(AlarmManager alarms, long at, PendingIntent pending) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()) {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending);
        } else {
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending);
        }
    }
}
