package com.example.myapplication;

import java.util.Map;
import java.util.Set;

/** Bugungi hisob: kim qancha ishlatilgan va hozir qaysi ilovalar ochiq. */
class DayUsage {
    final Map<String, Long> totals; // packageName -> millisekund
    final Set<String> openApps;

    DayUsage(Map<String, Long> totals, Set<String> openApps) {
        this.totals = totals;
        this.openApps = openApps;
    }

    long getMillis(String packageName) {
        Long millis = totals.get(packageName);
        return millis == null ? 0 : millis;
    }
}
