package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/** Oxirgi 7 kunlik statistika: diagramma va tanlangan kunning ilovalari. */
public class StatsActivity extends AppCompatActivity {

    private static final int DAYS = 7;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final StatsAppAdapter adapter = new StatsAppAdapter();

    private List<AppInfo> apps;
    private List<DayStats> days;
    private WeekChartView chart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_stats);
        SystemBars.updateIcons(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.statsRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish()); // "Orqaga" strelkasi

        RecyclerView list = findViewById(R.id.statsList);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        chart = findViewById(R.id.weekChart);
        chart.setOnDaySelectedListener(this::showDay);

        // Ma'lumotni fonda yig'amiz, keyin ekranga chiqaramiz.
        executor.execute(() -> {
            List<AppInfo> loadedApps = AppRepository.loadApps(this);
            List<DayStats> loadedDays = new UsageReader(this).readLastDays(DAYS);
            runOnUiThread(() -> {
                apps = loadedApps;
                days = loadedDays;
                showWeek();
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    /** Diagramma, haftalik jami va o'rtachani to'ldiradi, bugunni tanlaydi. */
    private void showWeek() {
        findViewById(R.id.statsProgress).setVisibility(View.GONE);
        findViewById(R.id.statsContent).setVisibility(View.VISIBLE);

        long[] minutes = new long[DAYS];
        String[] labels = new String[DAYS];
        String[] shortNames = getResources().getStringArray(R.array.weekdays_short);
        StringBuilder description = new StringBuilder();
        long weekTotal = 0;

        for (int i = 0; i < DAYS; i++) {
            minutes[i] = dayMinutes(days.get(i));
            weekTotal += minutes[i];
            Calendar day = calendarOf(i);
            labels[i] = i == DAYS - 1
                    ? getString(R.string.today)
                    : shortNames[day.get(Calendar.DAY_OF_WEEK) - 1];
            // Ekranni ovoz bilan o'qiydigan dasturlar (TalkBack) uchun matn.
            description.append(dayName(i)).append(": ")
                    .append(TimeText.format(this, minutes[i])).append(". ");
        }
        chart.setData(minutes, labels);
        chart.setContentDescription(description);

        TextView total = findViewById(R.id.weekTotal);
        total.setText(TimeText.format(this, weekTotal));
        TextView average = findViewById(R.id.dailyAverage);
        average.setText(TimeText.format(this, averageMinutes(minutes)));

        showDay(DAYS - 1);
    }

    /** Tanlangan kunning sarlavhasi va eng ko'p ishlatilgan ilovalari. */
    private void showDay(int index) {
        chart.setSelected(index);
        DayStats day = days.get(index);

        Calendar date = calendarOf(index);
        String[] months = getResources().getStringArray(R.array.months);
        TextView title = findViewById(R.id.dayTitle);
        title.setText(getString(R.string.day_title, dayName(index),
                date.get(Calendar.DAY_OF_MONTH), months[date.get(Calendar.MONTH)]));
        TextView dayTotal = findViewById(R.id.dayTotal);
        dayTotal.setText(TimeText.format(this, dayMinutes(day)));

        List<StatsAppAdapter.Row> rows = new ArrayList<>();
        for (AppInfo app : apps) {
            long appMinutes = TimeUnit.MILLISECONDS.toMinutes(day.getMillis(app.packageName));
            if (appMinutes > 0) {
                rows.add(new StatsAppAdapter.Row(app, appMinutes));
            }
        }
        rows.sort((a, b) -> Long.compare(b.minutes, a.minutes)); // Ko'pdan kamga
        adapter.setRows(rows);
        findViewById(R.id.statsEmpty).setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /**
     * Kunlik o'rtacha. Ma'lumot bor birinchi kundan boshlab hisoblanadi: telefon tarixi
     * 7 kundan qisqa bo'lsa, bo'sh kunlar o'rtachani noto'g'ri kamaytirmasin.
     */
    static long averageMinutes(long[] minutes) {
        int first = 0;
        while (first < minutes.length && minutes[first] == 0) {
            first++;
        }
        if (first == minutes.length) {
            return 0; // Umuman ma'lumot yo'q.
        }
        long total = 0;
        for (int i = first; i < minutes.length; i++) {
            total += minutes[i];
        }
        return total / (minutes.length - first);
    }

    /** Ro'yxatdagi ilovalarning shu kungi jami vaqti, daqiqada. */
    private long dayMinutes(DayStats day) {
        long millis = 0;
        for (AppInfo app : apps) {
            millis += day.getMillis(app.packageName);
        }
        return TimeUnit.MILLISECONDS.toMinutes(millis);
    }

    private Calendar calendarOf(int index) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(days.get(index).dayStart);
        return calendar;
    }

    /** "Bugun", "Kecha" yoki hafta kunining to'liq nomi. */
    private String dayName(int index) {
        if (index == DAYS - 1) {
            return getString(R.string.today);
        }
        if (index == DAYS - 2) {
            return getString(R.string.yesterday);
        }
        String[] names = getResources().getStringArray(R.array.weekdays);
        return names[calendarOf(index).get(Calendar.DAY_OF_WEEK) - 1];
    }
}
