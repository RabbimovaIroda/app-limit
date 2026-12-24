package com.example.myapplication;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Qoida bo'yicha bugun necha marta ochilgani. Kalit "kun:qoida", shuning uchun
 * yangi kun boshlanganda hisob o'z-o'zidan noldan boshlanadi (yarim tunda nollash).
 * Qayerda saqlash {@link Storage} orqali beriladi: ilovada SharedPreferences, testda xarita.
 */
class OpenCounter {

    interface Storage {
        int get(String key);

        void put(String key, int value);

        Set<String> keys();

        void remove(String key);
    }

    private final Storage storage;

    OpenCounter(Storage storage) {
        this.storage = storage;
    }

    private static String key(int dayKey, String ruleId) {
        return dayKey + ":" + ruleId;
    }

    int used(int dayKey, String ruleId) {
        return storage.get(key(dayKey, ruleId));
    }

    int remaining(int dayKey, BlockRule rule) {
        return Math.max(0, rule.maxOpens - used(dayKey, rule.id));
    }

    /** Yana bir marta ochish mumkinmi? */
    boolean canOpen(int dayKey, BlockRule rule) {
        return used(dayKey, rule.id) < rule.maxOpens;
    }

    /** Bir marta ochildi deb yozadi. O'tgan kunlarning yozuvlarini tozalaydi. */
    void countOpen(int dayKey, String ruleId) {
        List<String> old = new ArrayList<>();
        for (String key : storage.keys()) {
            if (!key.startsWith(dayKey + ":")) {
                old.add(key);
            }
        }
        for (String key : old) {
            storage.remove(key);
        }
        storage.put(key(dayKey, ruleId), used(dayKey, ruleId) + 1);
    }
}
