package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Tezkor bloklash ma'lumotlari: tanlangan ilovalar, faol sessiya va tugagan sessiyalar tarixi.
 * Hammasi telefonning o'zida (SharedPreferences) saqlanadi: ilova yopilsa yoki telefon
 * qayta yoqilsa ham tiklanadi. Ilova oynasi ham, fondagi xizmat ham shu klassdan foydalanadi.
 */
class BlockStore {

    private static final String FILE = "blocking";
    private static final String QUICK_APPS = "quickApps";
    private static final String SESSION_START = "sessionStart";
    private static final String SESSION_END = "sessionEnd";
    private static final String SESSION_APPS = "sessionApps";
    private static final String HISTORY = "history";
    private static final String POMO_START = "pomoStart";
    private static final String POMO_FOCUS = "pomoFocus";
    private static final String POMO_BREAK = "pomoBreak";
    private static final String POMO_CYCLES = "pomoCycles";
    private static final String POMO_APPS = "pomoApps";
    private static final String POMO_NOTIFIED = "pomoNotified";
    // Oxirgi tanlangan sozlamalar: keyingi safar shular taklif qilinadi.
    private static final String POMO_DEF_FOCUS = "pomoDefFocus";
    private static final String POMO_DEF_BREAK = "pomoDefBreak";
    private static final String POMO_DEF_CYCLES = "pomoDefCycles";
    private static final long KEEP_HISTORY = TimeUnit.DAYS.toMillis(30);

    // Ekran va fon xizmati bir vaqtda o'zgartirmasligi uchun.
    private static final Object LOCK = new Object();

    private final SharedPreferences prefs;

    BlockStore(Context context) {
        prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    /** Tezkor bloklash uchun tanlangan ilovalar. */
    Set<String> getQuickApps() {
        return new HashSet<>(prefs.getStringSet(QUICK_APPS, Collections.emptySet()));
    }

    void setQuickApps(Set<String> apps) {
        prefs.edit().putStringSet(QUICK_APPS, new HashSet<>(apps)).apply();
    }

    /** Hozir davom etayotgan sessiya yoki null. Vaqti tugaganini shu yerda tarixga yozadi. */
    BlockSession getActiveSession(long now) {
        synchronized (LOCK) {
            if (!prefs.contains(SESSION_START)) {
                return null;
            }
            BlockSession session = new BlockSession(prefs.getLong(SESSION_START, 0),
                    prefs.getLong(SESSION_END, BlockSession.UNTIL_STOPPED),
                    new HashSet<>(prefs.getStringSet(SESSION_APPS, Collections.emptySet())));
            if (session.isActive(now)) {
                return session;
            }
            addHistory(new SessionStats.Entry(session.startedAt, session.endsAt,
                    session.endsAt - session.startedAt, false));
            clearSession();
            return null;
        }
    }

    /**
     * Yangi sessiya boshlaydi. {@code durationMillis} 0 bo'lsa, foydalanuvchi o'zi
     * to'xtatmaguncha davom etadi.
     */
    void startSession(Set<String> apps, long durationMillis, long now) {
        synchronized (LOCK) {
            long end = durationMillis > 0 ? now + durationMillis : BlockSession.UNTIL_STOPPED;
            prefs.edit()
                    .putLong(SESSION_START, now)
                    .putLong(SESSION_END, end)
                    .putStringSet(SESSION_APPS, new HashSet<>(apps))
                    .apply();
        }
    }

    /** Sessiyani muddatidan oldin to'xtatadi. */
    void stopSession(long now) {
        synchronized (LOCK) {
            BlockSession session = getActiveSession(now);
            if (session != null) {
                addHistory(new SessionStats.Entry(session.startedAt, now, now - session.startedAt, false));
                clearSession();
            }
        }
    }

    private void clearSession() {
        prefs.edit().remove(SESSION_START).remove(SESSION_END).remove(SESSION_APPS).apply();
    }

    /** Tarixga bitta seans qo'shadi (Insights statistikasi uchun). 30 kundan eskilari o'chadi. */
    private void addHistory(SessionStats.Entry entry) {
        if (entry.end <= entry.start) {
            return;
        }
        List<String> kept = new ArrayList<>();
        for (String item : prefs.getString(HISTORY, "").split(",")) {
            SessionStats.Entry old = SessionStats.parse(item);
            if (old != null && old.end > entry.end - KEEP_HISTORY) {
                kept.add(item);
            }
        }
        kept.add(entry.format());
        prefs.edit().putString(HISTORY, String.join(",", kept)).apply();
    }

    /** Tugagan seanslar va hozir davom etayotgani (shu paytgacha bo'lgan qismi). */
    List<SessionStats.Entry> getHistory(long now) {
        List<SessionStats.Entry> entries = SessionStats.parseAll(prefs.getString(HISTORY, ""));
        BlockSession session = getActiveSession(now);
        if (session != null && now > session.startedAt) {
            entries.add(new SessionStats.Entry(session.startedAt, now, now - session.startedAt, false));
        }
        Pomodoro pomodoro = getRunningPomodoro(now);
        if (pomodoro != null && now > pomodoro.start) {
            entries.add(new SessionStats.Entry(pomodoro.start, now, pomodoro.focusDone(now), true));
        }
        return entries;
    }

    // ---- Pomodoro ----

    /** Saqlangan pomodoro (vaqti tugagan bo'lsa ham) yoki null. */
    Pomodoro getPomodoro() {
        if (!prefs.contains(POMO_START)) {
            return null;
        }
        return new Pomodoro(prefs.getLong(POMO_START, 0), prefs.getLong(POMO_FOCUS, 0),
                prefs.getLong(POMO_BREAK, 0), prefs.getInt(POMO_CYCLES, 1),
                prefs.getStringSet(POMO_APPS, Collections.emptySet()));
    }

    /** Hozir davom etayotgan pomodoro yoki null. */
    Pomodoro getRunningPomodoro(long now) {
        Pomodoro pomodoro = getPomodoro();
        return pomodoro != null && pomodoro.isRunning(now) ? pomodoro : null;
    }

    void startPomodoro(Set<String> apps, int focusMinutes, int breakMinutes, int cycles, long now) {
        synchronized (LOCK) {
            prefs.edit()
                    .putLong(POMO_START, now)
                    .putLong(POMO_FOCUS, TimeUnit.MINUTES.toMillis(focusMinutes))
                    .putLong(POMO_BREAK, TimeUnit.MINUTES.toMillis(breakMinutes))
                    .putInt(POMO_CYCLES, cycles)
                    .putStringSet(POMO_APPS, new HashSet<>(apps))
                    .putInt(POMO_NOTIFIED, -1)
                    .putInt(POMO_DEF_FOCUS, focusMinutes)
                    .putInt(POMO_DEF_BREAK, breakMinutes)
                    .putInt(POMO_DEF_CYCLES, cycles)
                    .apply();
        }
    }

    /** Pomodoroni tugatadi va uni (faqat fokus vaqti bilan) tarixga yozadi. */
    void finishPomodoro(long now) {
        synchronized (LOCK) {
            Pomodoro pomodoro = getPomodoro();
            if (pomodoro == null) {
                return;
            }
            long end = Math.min(now, pomodoro.end());
            if (pomodoro.focusDone(end) > 0) {
                addHistory(new SessionStats.Entry(pomodoro.start, end, pomodoro.focusDone(end), true));
            }
            prefs.edit().remove(POMO_START).remove(POMO_FOCUS).remove(POMO_BREAK)
                    .remove(POMO_CYCLES).remove(POMO_APPS).remove(POMO_NOTIFIED).apply();
        }
    }

    /** Qaysi bosqich haqida bildirishnoma chiqarilgan (takrorlamaslik uchun). */
    int getNotifiedPhase() {
        return prefs.getInt(POMO_NOTIFIED, -1);
    }

    void setNotifiedPhase(int index) {
        prefs.edit().putInt(POMO_NOTIFIED, index).apply();
    }

    int getDefaultFocus() {
        return prefs.getInt(POMO_DEF_FOCUS, 25);
    }

    int getDefaultBreak() {
        return prefs.getInt(POMO_DEF_BREAK, 5);
    }

    int getDefaultCycles() {
        return prefs.getInt(POMO_DEF_CYCLES, 4);
    }
}
