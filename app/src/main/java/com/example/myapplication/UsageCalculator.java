package com.example.myapplication;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * "Ochildi" va "yopildi" hodisalaridan har bir ilova ekranda qancha turganini hisoblaydi.
 * Android'ga bog'liq emas, shuning uchun uni emulatorsiz test qilish mumkin.
 */
class UsageCalculator {

    private final long dayStart;
    // Hozir ochiq turgan oynalar: ilova -> uning oynalari.
    private final Map<String, Set<String>> openScreens = new HashMap<>();
    // Ilova qachon ochilgani.
    private final Map<String, Long> openedAt = new HashMap<>();
    // Yig'ilgan vaqt, millisekundda.
    private final Map<String, Long> totals = new HashMap<>();

    UsageCalculator(long dayStart) {
        this.dayStart = dayStart;
    }

    void onOpened(String packageName, String screen, long time) {
        Set<String> screens = openScreens.get(packageName);
        if (screens == null) {
            screens = new HashSet<>();
            openScreens.put(packageName, screens);
        }
        if (screens.isEmpty()) {
            openedAt.put(packageName, time);
        }
        screens.add(screen);
    }

    void onClosed(String packageName, String screen, long time) {
        Set<String> screens = openScreens.get(packageName);
        // Oxirgi oyna yopilgandagina ilova yopilgan hisoblanadi.
        if (screens != null && screens.remove(screen) && screens.isEmpty()) {
            addTime(packageName, time);
        }
    }

    /** Ekran yoki telefon o'chganda hamma ilovani yopilgan deb hisoblaydi. */
    void onAllClosed(long time) {
        for (Map.Entry<String, Set<String>> entry : openScreens.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                addTime(entry.getKey(), time);
                entry.getValue().clear();
            }
        }
    }

    /** Hisobni yakunlaydi: hali ochiq ilovalarga hozirgacha bo'lgan vaqt qo'shiladi. */
    DayUsage finish(long now) {
        Set<String> openApps = new HashSet<>();
        for (Map.Entry<String, Set<String>> entry : openScreens.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                openApps.add(entry.getKey());
            }
        }
        onAllClosed(now);
        return new DayUsage(totals, openApps);
    }

    private void addTime(String packageName, long closedAt) {
        // Yarim tundan oldingi vaqt bugungi hisobga kirmaydi.
        long start = Math.max(openedAt.get(packageName), dayStart);
        if (closedAt > start) {
            Long old = totals.get(packageName);
            totals.put(packageName, (old == null ? 0 : old) + closedAt - start);
        }
    }
}
