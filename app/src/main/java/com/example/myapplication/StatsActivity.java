package com.example.myapplication;

import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Statistika: "Hafta" va "Kun" rejimlari. Ma'lumot bitta marta o'qiladi (oxirgi 14 kun:
 * bu hafta va o'tgan hafta), rejim almashganda faqat ekran qayta to'ldiriladi.
 */
public class StatsActivity extends AppCompatActivity {

    private static final int DAYS = 7;
    private static final AppCategory[] CATEGORIES = AppCategory.values();

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final StatsAppAdapter adapter = new StatsAppAdapter();

    private UsageReader usageReader;
    private List<AppInfo> apps;
    private List<DayStats> days;   // 14 kun: 0-6 o'tgan hafta, 7-13 bu hafta (oxirgisi bugun)
    private List<DayStats> hours;  // Tanlangan kunning 24 soati
    private long updatedAt;

    private boolean dayMode;
    private int selectedDay = DAYS - 1; // Bu haftadagi indeks: 6 = bugun
    private boolean categoriesTab;

    private BarChartView weekChart;
    private BarChartView miniChart;
    private BarChartView hourChart;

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
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setTitle(deviceName());

        RecyclerView list = findViewById(R.id.statsList);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        weekChart = findViewById(R.id.weekChart);
        miniChart = findViewById(R.id.miniChart);
        hourChart = findViewById(R.id.hourChart);
        miniChart.setShowAxis(false);
        // Haftalik ustun bosilsa - o'sha kunning "Kun" ko'rinishi ochiladi.
        weekChart.setOnBarClickListener(index -> {
            selectedDay = index;
            MaterialButtonToggleGroup toggle = findViewById(R.id.modeToggle);
            toggle.check(R.id.modeDay);
        });
        miniChart.setOnBarClickListener(this::selectDay);

        MaterialButtonToggleGroup toggle = findViewById(R.id.modeToggle);
        toggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                dayMode = checkedId == R.id.modeDay;
                if (days != null) {
                    if (dayMode) {
                        selectDay(selectedDay);
                    } else {
                        show();
                    }
                }
            }
        });

        TabLayout tabs = findViewById(R.id.listTabs);
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                categoriesTab = tab.getPosition() == 1;
                if (days != null) {
                    showList();
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        usageReader = new UsageReader(this);
        // Ma'lumotni fonda yig'amiz, keyin ekranga chiqaramiz.
        executor.execute(() -> {
            List<AppInfo> loadedApps = AppRepository.loadApps(this);
            List<DayStats> loadedDays = usageReader.readLastDays(DAYS * 2);
            List<DayStats> loadedHours = usageReader.readHours(loadedDays.get(DAYS * 2 - 1).dayStart);
            long now = System.currentTimeMillis();
            runOnUiThread(() -> {
                apps = loadedApps;
                days = loadedDays;
                hours = loadedHours;
                updatedAt = now;
                findViewById(R.id.statsProgress).setVisibility(View.GONE);
                findViewById(R.id.statsContent).setVisibility(View.VISIBLE);
                show();
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    /** Telefon nomi ("Iroda telefoni"), bo'lmasa modeli. */
    private String deviceName() {
        String name = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
            name = Settings.Global.getString(getContentResolver(), Settings.Global.DEVICE_NAME);
        }
        return TextUtils.isEmpty(name) ? Build.MODEL : name;
    }

    /** "Kun" rejimida boshqa kunni tanlaydi: uning 24 soati fonda o'qiladi. */
    private void selectDay(int index) {
        selectedDay = index;
        long dayStart = thisWeek(index).dayStart;
        if (hours != null && !hours.isEmpty() && hours.get(0).dayStart == dayStart) {
            show();
            return;
        }
        executor.execute(() -> {
            List<DayStats> loaded = usageReader.readHours(dayStart);
            runOnUiThread(() -> {
                hours = loaded;
                show();
            });
        });
    }

    private DayStats thisWeek(int index) {
        return days.get(DAYS + index);
    }

    // ---- Hisob-kitob ----

    /** Ro'yxatdagi ilovalarning vaqti kategoriyalar bo'yicha, millisekundda. */
    private long[] categoryMillis(List<DayStats> period) {
        long[] millis = new long[CATEGORIES.length];
        for (DayStats day : period) {
            for (AppInfo app : apps) {
                millis[app.category.ordinal()] += day.getMillis(app.packageName);
            }
        }
        return millis;
    }

    private static long sum(long[] values) {
        long total = 0;
        for (long value : values) {
            total += value;
        }
        return total;
    }

    /** Bitta kun (yoki soat) uchun diagramma ustuni: kategoriyalar bo'yicha daqiqalar. */
    private float[] bar(DayStats day) {
        long[] millis = categoryMillis(Collections.singletonList(day));
        float[] minutes = new float[millis.length];
        for (int i = 0; i < millis.length; i++) {
            minutes[i] = millis[i] / 60000f;
        }
        return minutes;
    }

    private int[] categoryColors() {
        int[] colors = new int[CATEGORIES.length];
        for (int i = 0; i < CATEGORIES.length; i++) {
            colors[i] = ContextCompat.getColor(this, CATEGORIES[i].colorRes);
        }
        return colors;
    }

    /** Har bir kunning jami daqiqasi: {@code from} dan boshlab 7 kun. */
    private long[] dayMinutes(int from) {
        long[] minutes = new long[DAYS];
        for (int i = 0; i < DAYS; i++) {
            minutes[i] = sum(categoryMillis(Collections.singletonList(days.get(from + i)))) / 60000;
        }
        return minutes;
    }

    // ---- Ekran ----

    private void show() {
        List<DayStats> period = dayMode
                ? Collections.singletonList(thisWeek(selectedDay))
                : days.subList(DAYS, DAYS * 2);
        TextView label = findViewById(R.id.heroLabel);
        TextView time = findViewById(R.id.heroTime);
        TextView badge = findViewById(R.id.deltaBadge);
        long[] periodMillis = categoryMillis(period);

        weekChart.setVisibility(dayMode ? View.GONE : View.VISIBLE);
        miniChart.setVisibility(dayMode ? View.VISIBLE : View.GONE);
        hourChart.setVisibility(dayMode ? View.VISIBLE : View.GONE);

        if (dayMode) {
            label.setText(DayNames.title(this, thisWeek(selectedDay).dayStart, DAYS - 1 - selectedDay));
            time.setText(TimeText.format(this, sum(periodMillis) / 60000));
            badge.setVisibility(View.GONE);
            showMiniChart();
            showHourChart();
        } else {
            long average = StatsMath.averageMinutes(dayMinutes(DAYS));
            label.setText(R.string.daily_average_label);
            time.setText(TimeText.format(this, average));
            showBadge(StatsMath.percentChange(StatsMath.averageMinutes(dayMinutes(0)), average));
            showWeekChart(average);
        }
        showLegend(periodMillis);
        TextView updated = findViewById(R.id.updatedText);
        updated.setText(getString(R.string.updated_at, DateFormat.getTimeFormat(this).format(new Date(updatedAt))));
        showList();
    }

    private void showBadge(Integer change) {
        TextView badge = findViewById(R.id.deltaBadge);
        if (change == null) { // O'tgan haftada ma'lumot yo'q: solishtirib bo'lmaydi.
            badge.setVisibility(View.GONE);
            return;
        }
        int textColor;
        int background;
        if (change < 0) {
            badge.setText(getString(R.string.delta_down, -change));
            badge.setContentDescription(getString(R.string.delta_down_description, -change));
            textColor = ContextCompat.getColor(this, R.color.status_green_text);
            background = ContextCompat.getColor(this, R.color.status_green);
        } else if (change > 0) {
            badge.setText(getString(R.string.delta_up, change));
            badge.setContentDescription(getString(R.string.delta_up_description, change));
            textColor = ContextCompat.getColor(this, R.color.status_red_text);
            background = ContextCompat.getColor(this, R.color.status_red);
        } else {
            badge.setText(R.string.delta_same);
            badge.setContentDescription(getString(R.string.delta_same_description));
            textColor = MaterialColors.getColor(badge, com.google.android.material.R.attr.colorOnSurfaceVariant);
            background = textColor;
        }
        badge.setTextColor(textColor);
        badge.setBackgroundResource(R.drawable.bg_badge);
        // Fon - shu rangning och varianti.
        badge.setBackgroundTintList(ColorStateList.valueOf(ColorUtils.setAlphaComponent(background, 40)));
        badge.setVisibility(View.VISIBLE);
    }

    private void showWeekChart(long average) {
        float[][] values = new float[DAYS][];
        int[][] colors = new int[DAYS][];
        String[] labels = new String[DAYS];
        StringBuilder description = new StringBuilder();
        int[] categoryColors = categoryColors();
        for (int i = 0; i < DAYS; i++) {
            DayStats day = thisWeek(i);
            values[i] = bar(day);
            colors[i] = categoryColors;
            labels[i] = DayNames.shortLabel(this, day.dayStart, DAYS - 1 - i);
            description.append(DayNames.fullName(this, day.dayStart, DAYS - 1 - i)).append(": ")
                    .append(TimeText.format(this, (long) sumOf(values[i]))).append(". ");
        }
        weekChart.setData(values, colors, labels, DAYS - 1);
        weekChart.setAverage(average > 0 ? average : -1);
        weekChart.setContentDescription(getString(R.string.week_chart_description, description));
    }

    /** 7 kunlik mini diagramma: tanlangan kun aksent rangda, qolganlari kulrang. */
    private void showMiniChart() {
        float[][] values = new float[DAYS][];
        int[][] colors = new int[DAYS][];
        String[] labels = new String[DAYS];
        int accent = MaterialColors.getColor(miniChart, androidx.appcompat.R.attr.colorPrimary);
        int gray = MaterialColors.getColor(miniChart, com.google.android.material.R.attr.colorOutline);
        StringBuilder description = new StringBuilder();
        for (int i = 0; i < DAYS; i++) {
            DayStats day = thisWeek(i);
            values[i] = new float[]{sumOf(bar(day))};
            colors[i] = new int[]{i == selectedDay ? accent : gray};
            labels[i] = DayNames.shortLabel(this, day.dayStart, DAYS - 1 - i);
            description.append(DayNames.fullName(this, day.dayStart, DAYS - 1 - i)).append(": ")
                    .append(TimeText.format(this, (long) values[i][0])).append(". ");
        }
        miniChart.setData(values, colors, labels, selectedDay);
        miniChart.setContentDescription(getString(R.string.week_chart_description, description));
    }

    /** 24 soatlik diagramma, kategoriyalar bo'yicha. */
    private void showHourChart() {
        float[][] values = new float[24][];
        int[][] colors = new int[24][];
        String[] labels = new String[24];
        int[] categoryColors = categoryColors();
        StringBuilder description = new StringBuilder();
        for (int h = 0; h < 24; h++) {
            values[h] = bar(hours.get(h));
            colors[h] = categoryColors;
            if (h % 6 == 0) {
                labels[h] = getString(R.string.hour_range, h);
            }
            long minutes = (long) sumOf(values[h]);
            if (minutes > 0) { // Faqat ishlatilgan soatlarni o'qiymiz.
                description.append(getString(R.string.hour_range, h)).append(": ")
                        .append(TimeText.format(this, minutes)).append(". ");
            }
        }
        hourChart.setData(values, colors, labels, -1);
        hourChart.setContentDescription(getString(R.string.hour_chart_description, description));
    }

    private static float sumOf(float[] values) {
        float total = 0;
        for (float value : values) {
            total += value;
        }
        return total;
    }

    /** Kategoriyalar bo'yicha jami (rangli nuqta + nom + vaqt) va "Jami ekran vaqti". */
    private void showLegend(long[] millis) {
        ViewGroup legend = findViewById(R.id.legend);
        legend.removeAllViews();
        long[] minutes = StatsMath.splitMinutes(millis);
        LayoutInflater inflater = LayoutInflater.from(this);
        for (AppCategory category : CATEGORIES) {
            View row = inflater.inflate(R.layout.item_legend, legend, false);
            row.findViewById(R.id.legendDot).setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(this, category.colorRes)));
            TextView name = row.findViewById(R.id.legendName);
            name.setText(category.nameRes);
            TextView time = row.findViewById(R.id.legendTime);
            time.setText(TimeText.format(this, minutes[category.ordinal()]));
            legend.addView(row);
        }
        TextView total = findViewById(R.id.totalTime);
        total.setText(TimeText.format(this, sum(millis) / 60000));
    }

    /** Pastdagi ro'yxat: "Ko'p ishlatilgan" ilovalar yoki "Kategoriyalar". */
    private void showList() {
        List<DayStats> period = dayMode
                ? Collections.singletonList(thisWeek(selectedDay))
                : days.subList(DAYS, DAYS * 2);
        List<StatsAppAdapter.Row> rows = new ArrayList<>();
        if (categoriesTab) {
            long[] minutes = StatsMath.splitMinutes(categoryMillis(period));
            for (AppCategory category : CATEGORIES) {
                if (minutes[category.ordinal()] > 0) {
                    @ColorInt int color = ContextCompat.getColor(this, category.colorRes);
                    rows.add(new StatsAppAdapter.Row(dot(color), true, getString(category.nameRes),
                            minutes[category.ordinal()], color));
                }
            }
        } else {
            for (AppInfo app : apps) {
                long millis = 0;
                for (DayStats day : period) {
                    millis += day.getMillis(app.packageName);
                }
                long minutes = millis / 60000;
                if (minutes > 0) {
                    rows.add(new StatsAppAdapter.Row(app.icon, false, app.name, minutes,
                            ContextCompat.getColor(this, app.category.colorRes)));
                }
            }
        }
        rows.sort((a, b) -> Long.compare(b.minutes, a.minutes)); // Ko'pdan kamga
        adapter.setRows(rows);
        findViewById(R.id.statsEmpty).setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** Kategoriya uchun rangli doiracha (ikonka o'rniga). */
    private GradientDrawable dot(@ColorInt int color) {
        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setColor(color);
        int size = Math.round(14 * getResources().getDisplayMetrics().density);
        dot.setSize(size, size);
        return dot;
    }
}
