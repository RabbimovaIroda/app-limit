package com.example.myapplication;

import java.util.Map;

/** Bitta kunning hisobi: qaysi ilova qancha ishlatilgan. */
class DayStats {
    final long dayStart;            // Kun boshlangan vaqt (00:00), millisekundda
    final Map<String, Long> totals; // packageName -> millisekund

    DayStats(long dayStart, Map<String, Long> totals) {
        this.dayStart = dayStart;
        this.totals = totals;
    }

    long getMillis(String packageName) {
        Long millis = totals.get(packageName);
        return millis == null ? 0 : millis;
    }
}
