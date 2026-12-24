package com.example.myapplication;

import android.content.res.ColorStateList;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.Calendar;
import java.util.List;
import java.util.concurrent.TimeUnit;

/** "Insights" tabi: bloklash seanslari va fokus vaqti, ekran vaqtiga havola. */
class InsightsPanel {

    private static final int DAYS = 7;

    private final AppCompatActivity activity;
    private final View root;
    private final BlockStore store;
    private long screenTimeMillis = -1;

    InsightsPanel(AppCompatActivity activity, View root, Runnable openStats) {
        this.activity = activity;
        this.root = root;
        this.store = new BlockStore(activity);
        root.findViewById(R.id.insightsOpenStats).setOnClickListener(v -> openStats.run());
        tint(R.id.legendQuick, quickColor());
        tint(R.id.legendPomodoro, pomodoroColor());
        BarChartView chart = root.findViewById(R.id.insightsChart);
        chart.setShowAxis(true);
    }

    private int quickColor() {
        return ContextCompat.getColor(activity, R.color.brand_primary);
    }

    private int pomodoroColor() {
        return ContextCompat.getColor(activity, R.color.cat_utilities);
    }

    private void tint(int id, int color) {
        ImageView dot = root.findViewById(id);
        dot.setImageTintList(ColorStateList.valueOf(color));
    }

    /** Bugungi ekran vaqti (bosh ekran hisoblagan). -1 - ruxsat yo'q yoki hali noma'lum. */
    void setScreenTime(long millis) {
        screenTimeMillis = millis;
        showScreenTime();
    }

    private String minutes(long millis) {
        return TimeText.format(activity, TimeUnit.MILLISECONDS.toMinutes(millis));
    }

    /** O'tgan vaqt: to'liq daqiqalarga pastga yaxlitlanadi ("1 s 21 d"). */
    private String elapsed(long millis) {
        long wholeMinutes = TimeUnit.MILLISECONDS.toMinutes(millis);
        return ShortTime.format(activity, TimeUnit.MINUTES.toMillis(wholeMinutes));
    }

    void refresh() {
        long now = System.currentTimeMillis();
        List<SessionStats.Entry> entries = store.getHistory(now);

        // Kun chegaralari Calendar orqali: soat o'zgarishi (DST) bo'lsa ham to'g'ri.
        long[] dayStarts = new long[DAYS + 1];
        Calendar day = Calendar.getInstance();
        day.set(Calendar.HOUR_OF_DAY, 0);
        day.set(Calendar.MINUTE, 0);
        day.set(Calendar.SECOND, 0);
        day.set(Calendar.MILLISECOND, 0);
        day.add(Calendar.DAY_OF_MONTH, -(DAYS - 1));
        for (int i = 0; i <= DAYS; i++) {
            dayStarts[i] = day.getTimeInMillis();
            day.add(Calendar.DAY_OF_MONTH, 1);
        }

        SessionStats.Day today = SessionStats.forDay(entries, dayStarts[DAYS - 1], dayStarts[DAYS]);
        showToday(today);

        float[][] values = new float[DAYS][];
        int[][] colors = new int[DAYS][];
        String[] labels = new String[DAYS];
        long weekTotal = 0;
        int weekSessions = 0;
        StringBuilder description = new StringBuilder();
        for (int i = 0; i < DAYS; i++) {
            SessionStats.Day stats = SessionStats.forDay(entries, dayStarts[i], dayStarts[i + 1]);
            values[i] = new float[]{stats.quickMillis / 60000f, stats.pomodoroMillis / 60000f};
            colors[i] = new int[]{quickColor(), pomodoroColor()};
            labels[i] = DayNames.shortLabel(activity, dayStarts[i], DAYS - 1 - i);
            weekTotal += stats.focusMillis();
            weekSessions += stats.sessions;
            description.append(DayNames.fullName(activity, dayStarts[i], DAYS - 1 - i)).append(": ")
                    .append(minutes(stats.focusMillis())).append(". ");
        }
        BarChartView chart = root.findViewById(R.id.insightsChart);
        chart.setData(values, colors, labels, DAYS - 1);
        chart.setAverage(weekTotal > 0 ? weekTotal / 60000f / DAYS : -1);
        chart.setContentDescription(activity.getString(R.string.insights_chart_description, description));

        TextView total = root.findViewById(R.id.insightsWeekTotal);
        total.setText(activity.getString(R.string.insights_week_total, minutes(weekTotal)));
        TextView average = root.findViewById(R.id.insightsWeekAverage);
        average.setText(activity.getString(R.string.insights_week_average,
                minutes(weekTotal / DAYS), weekSessions));
        root.findViewById(R.id.insightsEmpty).setVisibility(weekTotal == 0 ? View.VISIBLE : View.GONE);

        showScreenTime();
    }

    private void showToday(SessionStats.Day today) {
        TextView sessions = root.findViewById(R.id.insightsSessions);
        sessions.setText(String.valueOf(today.sessions));
        TextView focus = root.findViewById(R.id.insightsFocus);
        focus.setText(elapsed(today.focusMillis()));
        TextView longest = root.findViewById(R.id.insightsLongest);
        longest.setText(elapsed(today.longestMillis));

        // Ekran o'quvchisi uchun har bir katak to'liq gap bo'lib o'qiladi.
        root.findViewById(R.id.tileSessions).setContentDescription(
                activity.getString(R.string.insights_sessions_description, today.sessions));
        root.findViewById(R.id.tileFocus).setContentDescription(
                activity.getString(R.string.insights_focus_description, minutes(today.focusMillis())));
        root.findViewById(R.id.tileLongest).setContentDescription(
                activity.getString(R.string.insights_longest_description, minutes(today.longestMillis)));

        TextView split = root.findViewById(R.id.insightsSplit);
        split.setText(activity.getString(R.string.insights_split,
                minutes(today.quickMillis), minutes(today.pomodoroMillis)));
    }

    private void showScreenTime() {
        TextView text = root.findViewById(R.id.insightsScreenTime);
        text.setText(screenTimeMillis < 0
                ? activity.getString(R.string.insights_screen_unknown)
                : activity.getString(R.string.insights_screen_today, minutes(screenTimeMillis)));
    }
}
