package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;

/** Butun kun uchun umumiy maqsad (daqiqada). Limitdan farqli, hech narsani to'smaydi. */
class GoalStore {

    static final int NO_GOAL = 0;

    private final SharedPreferences prefs;

    GoalStore(Context context) {
        prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE);
    }

    int getGoalMinutes() {
        return prefs.getInt("dailyGoalMinutes", NO_GOAL);
    }

    void setGoalMinutes(int minutes) {
        prefs.edit().putInt("dailyGoalMinutes", minutes).apply();
    }
}
