package com.example.myapplication;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.content.res.ColorStateList;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.color.MaterialColors;

import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Bosh ekrandagi "Tezkor bloklash" kartasi va tepadagi qolgan vaqt nishoni.
 * Ma'lumot {@link BlockStore}da, bloklashning o'zini {@link BlockerService} bajaradi.
 */
class QuickBlockPanel {

    private static final long TICK = TimeUnit.SECONDS.toMillis(20);

    private final AppCompatActivity activity;
    private final BlockStore store;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = this::refreshAndTick;
    private final ActivityResultLauncher<String> notificationPermission;

    QuickBlockPanel(AppCompatActivity activity) {
        this.activity = activity;
        this.store = new BlockStore(activity);
        // Pomodoro bosqich almashganini bildirishnoma orqali aytadi (Android 13+ da ruxsat kerak).
        notificationPermission = activity.registerForActivityResult(
                new ActivityResultContracts.RequestPermission(), granted -> {
                    if (granted) {
                        PomodoroAlarm.update(activity, true);
                    } else {
                        Toast.makeText(activity, R.string.pomo_notifications_denied, Toast.LENGTH_LONG).show();
                    }
                });

        activity.findViewById(R.id.quickAppsButton).setOnClickListener(v -> openPicker());
        activity.findViewById(R.id.quickStartButton).setOnClickListener(v -> {
            if (store.getRunningPomodoro(now()) != null) {
                StrictGate.run(activity, () -> {
                    PomodoroAlarm.stop(activity);
                    toast(activity.getString(R.string.pomo_stopped));
                    refresh();
                });
            } else if (store.getActiveSession(now()) != null) {
                StrictGate.run(activity, () -> {
                    store.stopSession(now());
                    toast(activity.getString(R.string.quick_stopped));
                    refresh();
                });
            } else {
                start(0);
            }
        });
        activity.findViewById(R.id.quickTimerButton).setOnClickListener(v -> {
            if (store.getQuickApps().isEmpty()) {
                openPicker();
                return;
            }
            TimerSheet.show(activity, store.getQuickApps().size(),
                    minutes -> start(TimeUnit.MINUTES.toMillis(minutes)));
        });
        activity.findViewById(R.id.quickPomodoroButton).setOnClickListener(v -> {
            if (store.getQuickApps().isEmpty()) {
                openPicker();
                return;
            }
            PomodoroSheet.show(store, activity, store.getQuickApps().size(), this::startPomodoro);
        });
    }

    private static long now() {
        return System.currentTimeMillis();
    }

    private void toast(String text) {
        Toast.makeText(activity, text, Toast.LENGTH_SHORT).show();
    }

    private void openPicker() {
        activity.startActivity(new Intent(activity, AppPickerActivity.class));
    }

    /** Bloklashni boshlaydi. {@code durationMillis} 0 bo'lsa - to'xtatmaguncha. */
    private void start(long durationMillis) {
        Set<String> apps = store.getQuickApps();
        if (apps.isEmpty()) { // Avval nimani bloklashni tanlash kerak.
            openPicker();
            return;
        }
        store.startSession(apps, durationMillis, now());
        if (!BlockerService.isEnabled(activity)) {
            // Sessiya saqlandi, lekin ruxsatsiz to'sib bo'lmaydi: shuni aytamiz.
            toast(activity.getString(R.string.quick_needs_accessibility));
        } else {
            toast(activity.getString(R.string.quick_started, apps.size()));
        }
        refresh();
    }

    private void startPomodoro(int focusMinutes, int breakMinutes, int cycles) {
        Set<String> apps = store.getQuickApps();
        store.startPomodoro(apps, focusMinutes, breakMinutes, cycles, now());
        PomodoroAlarm.update(activity, false);
        if (!BlockerService.isEnabled(activity)) {
            toast(activity.getString(R.string.quick_needs_accessibility));
        } else {
            toast(activity.getString(R.string.pomo_started, apps.size()));
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(activity, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
        refresh();
    }

    /** Ekran ko'ringanda chaqiriladi: kartani yangilaydi va vaqtni yurgizadi. */
    void onResume() {
        refreshAndTick();
    }

    void onPause() {
        handler.removeCallbacks(tick);
    }

    private void refreshAndTick() {
        refresh();
        handler.removeCallbacks(tick);
        if (store.getActiveSession(now()) != null || store.getRunningPomodoro(now()) != null) {
            handler.postDelayed(tick, TICK);
        }
    }

    /** Tugma foni va matni (ikonkasi bilan) rangini mavzudan oladi. */
    private static void paint(MaterialButton button, int backgroundAttr, int contentAttr) {
        int content = MaterialColors.getColor(button, contentAttr);
        button.setBackgroundTintList(ColorStateList.valueOf(MaterialColors.getColor(button, backgroundAttr)));
        button.setTextColor(content);
        button.setIconTint(ColorStateList.valueOf(content));
    }

    /** "To'xtatish" tugmasi: Strict Mode'da qulf belgisi bilan. */
    private void showStop(MaterialButton button) {
        boolean strict = StrictGate.isOn(activity);
        button.setText(R.string.quick_stop);
        button.setIconResource(strict ? R.drawable.ic_lock : R.drawable.ic_stop);
        button.setContentDescription(strict ? activity.getString(R.string.quick_stop_strict) : null);
        // Qizil tugma: Material'ning xato ranglari ikkala rejimda ham o'qiladi.
        paint(button, androidx.appcompat.R.attr.colorError,
                com.google.android.material.R.attr.colorOnError);
    }

    void refresh() {
        long now = now();
        if (store.getPomodoro() != null) {
            // Budilnik kechiksa ham bosqich va yakun o'z vaqtida qayd etiladi.
            PomodoroAlarm.update(activity, false);
        }
        BlockSession session = store.getActiveSession(now);
        int count = store.getQuickApps().size();

        MaterialButton appsButton = activity.findViewById(R.id.quickAppsButton);
        String countText = count == 0
                ? activity.getString(R.string.quick_apps_none)
                : activity.getString(R.string.quick_apps_count, count);
        appsButton.setText(countText);
        appsButton.setContentDescription(activity.getString(R.string.quick_apps_action, countText));

        TextView status = activity.findViewById(R.id.quickStatus);
        MaterialButton startButton = activity.findViewById(R.id.quickStartButton);
        Button timerButton = activity.findViewById(R.id.quickTimerButton);
        Button pomodoroButton = activity.findViewById(R.id.quickPomodoroButton);
        View pill = activity.findViewById(R.id.sessionPill);

        Pomodoro pomodoro = store.getRunningPomodoro(now);
        if (pomodoro != null) {
            showPomodoro(pomodoro, now, status, startButton, timerButton, pomodoroButton, pill);
            return;
        }
        if (session == null) {
            status.setText(R.string.quick_idle);
            startButton.setText(R.string.quick_start);
            startButton.setIconResource(R.drawable.ic_play);
            startButton.setContentDescription(null);
            paint(startButton, androidx.appcompat.R.attr.colorPrimary,
                    com.google.android.material.R.attr.colorOnPrimary);
            timerButton.setEnabled(true);
            pomodoroButton.setEnabled(true);
            pill.setVisibility(View.GONE);
            return;
        }

        String left = session.hasTimer() ? ShortTime.format(activity, session.remainingMillis(now)) : null;
        status.setText(left != null
                ? activity.getString(R.string.quick_active_timer, left)
                : activity.getString(R.string.quick_active_manual));
        showStop(startButton);
        // Faol sessiya paytida yangisini boshlab bo'lmaydi.
        timerButton.setEnabled(false);
        pomodoroButton.setEnabled(false);

        // Tepadagi nishon: halqa qolgan ulushni ko'rsatadi.
        ProgressRingView ring = activity.findViewById(R.id.sessionRing);
        ring.setProgress(session.remainingFraction(now),
                ContextCompat.getColor(activity, R.color.status_green));
        TextView pillText = activity.findViewById(R.id.sessionPillText);
        pillText.setText(left != null ? left : activity.getString(R.string.session_pill_manual));
        pill.setContentDescription(left != null
                ? activity.getString(R.string.session_pill_timer, left)
                : activity.getString(R.string.session_pill_manual));
        pill.setVisibility(View.VISIBLE);
    }

    private void showPomodoro(Pomodoro pomodoro, long now, TextView status, MaterialButton startButton,
                              Button timerButton, Button pomodoroButton, View pill) {
        int index = pomodoro.phaseIndex(now);
        boolean focus = Pomodoro.phaseOf(index) == Pomodoro.Phase.FOCUS;
        long left = pomodoro.phaseEnd(index) - now;
        String leftText = ShortTime.format(activity, left);
        int cycle = Pomodoro.cycleOf(index);
        status.setText(activity.getString(focus ? R.string.quick_pomo_focus : R.string.quick_pomo_break,
                cycle, pomodoro.cycles, leftText));
        showStop(startButton);
        timerButton.setEnabled(false);
        pomodoroButton.setEnabled(false);

        // Fokusda yashil, tanaffusda sariq halqa: bosqichning qolgan ulushi.
        long length = focus ? pomodoro.focusMillis : pomodoro.breakMillis;
        ProgressRingView ring = activity.findViewById(R.id.sessionRing);
        ring.setProgress((float) left / length, ContextCompat.getColor(activity,
                focus ? R.color.status_green : R.color.status_amber));
        TextView pillText = activity.findViewById(R.id.sessionPillText);
        pillText.setText(leftText);
        pill.setContentDescription(activity.getString(
                focus ? R.string.session_pill_focus : R.string.session_pill_break, leftText));
        pill.setVisibility(View.VISIBLE);
    }
}
