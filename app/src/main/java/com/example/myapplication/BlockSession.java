package com.example.myapplication;

import java.util.Collections;
import java.util.Set;

/**
 * Bitta bloklash sessiyasi: qachon boshlangan, qachon tugaydi va qaysi ilovalar to'silgan.
 * Vaqtlar soat bo'yicha (millisekund) saqlanadi, shuning uchun telefon qayta yoqilsa ham
 * sessiya to'g'ri davom etadi. Android'ga bog'liq emas, shuning uchun test qilinadi.
 */
class BlockSession {

    /** {@link #endsAt} shu bo'lsa: foydalanuvchi o'zi to'xtatmaguncha davom etadi. */
    static final long UNTIL_STOPPED = 0;

    final long startedAt;
    final long endsAt;
    final Set<String> apps;

    BlockSession(long startedAt, long endsAt, Set<String> apps) {
        this.startedAt = startedAt;
        this.endsAt = endsAt;
        this.apps = Collections.unmodifiableSet(apps);
    }

    boolean hasTimer() {
        return endsAt != UNTIL_STOPPED;
    }

    /** Sessiya hali davom etyaptimi? */
    boolean isActive(long now) {
        return !hasTimer() || now < endsAt;
    }

    /** Shu ilova hozir to'silganmi? */
    boolean blocks(String packageName, long now) {
        return isActive(now) && apps.contains(packageName);
    }

    /** Taymer tugashiga qancha qolgan. Taymersiz sessiyada -1. */
    long remainingMillis(long now) {
        if (!hasTimer()) {
            return -1;
        }
        return Math.max(0, endsAt - now);
    }

    /** Taymerning qancha qismi qolgan: 1 - endi boshlandi, 0 - tugadi. Taymersizda 1. */
    float remainingFraction(long now) {
        if (!hasTimer()) {
            return 1;
        }
        long total = endsAt - startedAt;
        return total <= 0 ? 0 : (float) remainingMillis(now) / total;
    }
}
