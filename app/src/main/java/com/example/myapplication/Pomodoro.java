package com.example.myapplication;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Bitta pomodoro: fokus → tanaffus → fokus → ... → fokus (oxirgi tanaffus yo'q).
 * Faqat boshlanish vaqti va uzunliklar saqlanadi, qolgani hisoblab topiladi:
 * shuning uchun ilova yopilsa yoki telefon qayta yoqilsa ham holat to'g'ri chiqadi.
 * Android'ga bog'liq emas.
 */
class Pomodoro {

    enum Phase { FOCUS, BREAK }

    final long start;
    final long focusMillis;
    final long breakMillis;
    final int cycles;
    final Set<String> apps;

    Pomodoro(long start, long focusMillis, long breakMillis, int cycles, Set<String> apps) {
        this.start = start;
        this.focusMillis = focusMillis;
        this.breakMillis = breakMillis;
        this.cycles = cycles;
        this.apps = Collections.unmodifiableSet(new HashSet<>(apps));
    }

    long end() {
        return start + cycles * focusMillis + (cycles - 1) * breakMillis;
    }

    boolean isRunning(long now) {
        return now >= start && now < end();
    }

    /** Bosqich raqami: 0 - 1-fokus, 1 - 1-tanaffus, 2 - 2-fokus ... Tugagan bo'lsa -1. */
    int phaseIndex(long now) {
        if (!isRunning(now)) {
            return -1;
        }
        long round = focusMillis + breakMillis;
        long elapsed = now - start;
        long k = elapsed / round;
        return (int) (elapsed % round < focusMillis ? 2 * k : 2 * k + 1);
    }

    static Phase phaseOf(int index) {
        return index % 2 == 0 ? Phase.FOCUS : Phase.BREAK;
    }

    /** Nechanchi tsikl (1 dan boshlab). */
    static int cycleOf(int index) {
        return index / 2 + 1;
    }

    long phaseStart(int index) {
        long k = index / 2;
        return start + k * (focusMillis + breakMillis) + (index % 2 == 0 ? 0 : focusMillis);
    }

    long phaseEnd(int index) {
        return phaseStart(index) + (index % 2 == 0 ? focusMillis : breakMillis);
    }

    boolean isLastFocus(int index) {
        return index == 2 * (cycles - 1);
    }

    /** Hozir shu ilova yopiqmi (faqat fokus paytida). */
    boolean blocks(String pkg, long now) {
        int index = phaseIndex(now);
        return index >= 0 && phaseOf(index) == Phase.FOCUS && apps.contains(pkg);
    }

    /** {@code now} gacha o'tgan jami fokus vaqti. */
    long focusDone(long now) {
        long elapsed = Math.min(now, end()) - start;
        if (elapsed <= 0) {
            return 0;
        }
        long round = focusMillis + breakMillis;
        return (elapsed / round) * focusMillis + Math.min(elapsed % round, focusMillis);
    }
}
