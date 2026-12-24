package com.example.myapplication;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import java.util.concurrent.TimeUnit;

/** Pomodoro bildirishnomalari: hozirgi bosqich (orqaga sanash bilan) va yakun. */
class PomodoroNotifier {

    private static final String CHANNEL = "pomodoro";
    private static final int ID = 7;

    private static void ensureChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL,
                    context.getString(R.string.pomo_channel), NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription(context.getString(R.string.pomo_channel_description));
            context.getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    /** Bildirishnomaga bosilsa ilova ochiladi. */
    private static PendingIntent openApp(Context context) {
        Intent intent = new Intent(context, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE);
    }

    private static NotificationCompat.Builder builder(Context context) {
        ensureChannel(context);
        return new NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.ic_pomodoro)
                .setColor(ContextCompat.getColor(context, R.color.brand_primary))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setContentIntent(openApp(context));
    }

    static void phase(Context context, Pomodoro pomodoro, int index) {
        int cycle = Pomodoro.cycleOf(index);
        NotificationCompat.Builder builder = builder(context)
                .setOngoing(true)
                // Vaqt bildirishnomaning o'zida orqaga sanaladi.
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
                .setShowWhen(true)
                .setWhen(pomodoro.phaseEnd(index));
        if (Pomodoro.phaseOf(index) == Pomodoro.Phase.FOCUS) {
            builder.setContentTitle(context.getString(R.string.pomo_notif_focus_title, cycle, pomodoro.cycles))
                    .setContentText(pomodoro.isLastFocus(index)
                            ? context.getString(R.string.pomo_notif_focus_last, pomodoro.apps.size())
                            : context.getString(R.string.pomo_notif_focus_text, pomodoro.apps.size(),
                            TimeUnit.MILLISECONDS.toMinutes(pomodoro.breakMillis)));
        } else {
            builder.setContentTitle(context.getString(R.string.pomo_notif_break_title, cycle, pomodoro.cycles))
                    .setContentText(context.getString(R.string.pomo_notif_break_text,
                            TimeUnit.MILLISECONDS.toMinutes(pomodoro.breakMillis)));
        }
        notify(context, builder);
    }

    static void finished(Context context, Pomodoro pomodoro) {
        long minutes = TimeUnit.MILLISECONDS.toMinutes(pomodoro.focusDone(pomodoro.end()));
        notify(context, builder(context)
                .setAutoCancel(true)
                .setContentTitle(context.getString(R.string.pomo_notif_done_title))
                .setContentText(context.getString(R.string.pomo_notif_done_text,
                        pomodoro.cycles, TimeText.format(context, minutes))));
    }

    static void cancel(Context context) {
        NotificationManagerCompat.from(context).cancel(ID);
    }

    /** Android 13+ da ruxsat berilmagan bo'lsa, jim o'tkazib yuboramiz. */
    private static void notify(Context context, NotificationCompat.Builder builder) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        NotificationManagerCompat.from(context).notify(ID, builder.build());
    }
}
