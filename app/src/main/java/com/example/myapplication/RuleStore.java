package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Jadvallar va ochish limitlarini telefonda (SharedPreferences, JSON ko'rinishida) saqlaydi.
 * Har bir o'zgarishdan keyin "budilnik" qayta qo'yiladi.
 */
class RuleStore {

    private static final String FILE = "rules";
    private static final String KEY = "rules";

    private final Context context;
    private final SharedPreferences prefs;

    RuleStore(Context context) {
        this.context = context.getApplicationContext();
        prefs = this.context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    List<BlockRule> getAll() {
        List<BlockRule> rules = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(prefs.getString(KEY, "[]"));
            for (int i = 0; i < array.length(); i++) {
                rules.add(fromJson(array.getJSONObject(i)));
            }
        } catch (JSONException e) {
            // Buzilgan yozuv: bo'sh ro'yxat qaytaramiz, ilova qulamasin.
        }
        return rules;
    }

    BlockRule get(String id) {
        for (BlockRule rule : getAll()) {
            if (rule.id.equals(id)) {
                return rule;
            }
        }
        return null;
    }

    /** Yangi qoidani qo'shadi yoki borini yangilaydi. */
    void save(BlockRule rule) {
        if (rule.id == null) {
            rule.id = UUID.randomUUID().toString();
        }
        List<BlockRule> rules = getAll();
        boolean replaced = false;
        for (int i = 0; i < rules.size(); i++) {
            if (rules.get(i).id.equals(rule.id)) {
                rules.set(i, rule);
                replaced = true;
            }
        }
        if (!replaced) {
            rules.add(rule);
        }
        write(rules);
    }

    void delete(String id) {
        List<BlockRule> rules = getAll();
        rules.removeIf(rule -> rule.id.equals(id));
        write(rules);
    }

    private void write(List<BlockRule> rules) {
        JSONArray array = new JSONArray();
        try {
            for (BlockRule rule : rules) {
                array.put(toJson(rule));
            }
        } catch (JSONException e) {
            return;
        }
        prefs.edit().putString(KEY, array.toString()).apply();
        RuleAlarms.reschedule(context, rules);
    }

    private static JSONObject toJson(BlockRule rule) throws JSONException {
        JSONObject json = new JSONObject();
        json.put("id", rule.id);
        json.put("name", rule.name);
        json.put("icon", rule.icon);
        json.put("type", rule.type.name());
        json.put("apps", new JSONArray(rule.apps));
        json.put("enabled", rule.enabled);
        json.put("pausedUntil", rule.pausedUntil);
        json.put("days", rule.days);
        json.put("start", rule.startMinute);
        json.put("end", rule.endMinute);
        json.put("maxOpens", rule.maxOpens);
        return json;
    }

    private static BlockRule fromJson(JSONObject json) throws JSONException {
        BlockRule rule = new BlockRule();
        rule.id = json.getString("id");
        rule.name = json.optString("name");
        rule.icon = json.optString("icon", "🎯");
        rule.type = BlockRule.Type.valueOf(json.optString("type", "SCHEDULE"));
        JSONArray apps = json.optJSONArray("apps");
        Set<String> set = rule.apps;
        for (int i = 0; apps != null && i < apps.length(); i++) {
            set.add(apps.getString(i));
        }
        rule.enabled = json.optBoolean("enabled", true);
        rule.pausedUntil = json.optLong("pausedUntil");
        rule.days = json.optInt("days", BlockRule.EVERY_DAY);
        rule.startMinute = json.optInt("start", 9 * 60);
        rule.endMinute = json.optInt("end", 17 * 60);
        rule.maxOpens = json.optInt("maxOpens", 5);
        return rule;
    }

    /** Bugungi ochishlar hisobi (SharedPreferences "opens" faylida). */
    static OpenCounter openCounter(Context context) {
        SharedPreferences opens = context.getSharedPreferences("opens", Context.MODE_PRIVATE);
        return new OpenCounter(new OpenCounter.Storage() {
            @Override
            public int get(String key) {
                return opens.getInt(key, 0);
            }

            @Override
            public void put(String key, int value) {
                opens.edit().putInt(key, value).apply();
            }

            @Override
            public Set<String> keys() {
                return new java.util.HashSet<>(opens.getAll().keySet());
            }

            @Override
            public void remove(String key) {
                opens.edit().remove(key).apply();
            }
        });
    }

    static int today() {
        return LimitRules.dayKey(Calendar.getInstance());
    }
}
