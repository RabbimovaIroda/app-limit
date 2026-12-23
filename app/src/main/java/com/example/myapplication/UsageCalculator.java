package com.example.myapplication;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * "Ochildi" va "yopildi" hodisalaridan har bir ilova ekranda qancha turganini hisoblaydi.
 * Vaqtni kunlarga bo'lib hisoblaydi: 23:50 dan 00:10 gacha bo'lgan sessiyaning
 * 10 daqiqasi kechaga, 10 daqiqasi bugunga yoziladi.
 * Android'ga bog'liq emas, shuning uchun uni emulatorsiz test qilish mumkin.
 */
class UsageCalculator {

    // Har bir kun boshlangan vaqt (00:00), eskisidan yangisiga. Oxirgisi - bugun.
    private final long[] dayStarts;
    // Hozir ochiq turgan oynalar: ilova -> uning oynalari.
    private final Map<String, Set<String>> openScreens = new HashMap<>();
    // Ilova qachon ochilgani.
    private final Map<String, Long> openedAt = new HashMap<>();
    // Har bir kun uchun yig'ilgan vaqt: ilova -> millisekund.
    private final List<Map<String, Long>> dayTotals = new ArrayList<>();

    UsageCalculator(long... dayStarts) {
        this.dayStarts = dayStarts;
        for (int i = 0; i < dayStarts.length; i++) {
            dayTotals.add(new HashMap<>());
        }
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

    /** Hisobni yakunlaydi: oxirgi kun (bugun) va hozir ochiq ilovalar. */
    DayUsage finish(long now) {
        Set<String> openApps = new HashSet<>();
        for (Map.Entry<String, Set<String>> entry : openScreens.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                openApps.add(entry.getKey());
            }
        }
        onAllClosed(now);
        return new DayUsage(dayTotals.get(dayTotals.size() - 1), openApps);
    }

    /** Hisobni yakunlaydi va har bir kunning natijasini qaytaradi, eskisidan yangisiga. */
    List<Map<String, Long>> finishDays(long now) {
        onAllClosed(now); // Hali ochiq ilovalarga hozirgacha bo'lgan vaqt qo'shiladi.
        return dayTotals;
    }

    /** Sessiyani kunlarga bo'lib qo'shadi. Birinchi kundan oldingi vaqt hisobga kirmaydi. */
    private void addTime(String packageName, long closedAt) {
        long openTime = openedAt.get(packageName);
        for (int i = 0; i < dayStarts.length; i++) {
            long dayEnd = i + 1 < dayStarts.length ? dayStarts[i + 1] : Long.MAX_VALUE;
            // Sessiyaning shu kunga to'g'ri keladigan qismi.
            long from = Math.max(openTime, dayStarts[i]);
            long to = Math.min(closedAt, dayEnd);
            if (to > from) {
                Map<String, Long> totals = dayTotals.get(i);
                Long old = totals.get(packageName);
                totals.put(packageName, (old == null ? 0 : old) + to - from);
            }
        }
    }
}
