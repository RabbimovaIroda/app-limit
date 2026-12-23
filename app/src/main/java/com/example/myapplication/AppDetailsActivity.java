package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/** Bitta ilova: bugungi vaqt, limit va oxirgi 7 kunlik diagramma. */
public class AppDetailsActivity extends AppCompatActivity {

    private static final String EXTRA_PACKAGE = "package";
    private static final int DAYS = 7;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private String packageName;
    private String appName;
    private LimitStore limitStore;
    private UsageReader usageReader;
    private List<DayStats> days = Collections.emptyList();
    private WeekChartView chart;

    static Intent createIntent(Context context, String packageName) {
        return new Intent(context, AppDetailsActivity.class).putExtra(EXTRA_PACKAGE, packageName);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_app_details);
        SystemBars.updateIcons(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detailsRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        packageName = getIntent().getStringExtra(EXTRA_PACKAGE);
        limitStore = new LimitStore(this);
        usageReader = new UsageReader(this);

        PackageManager pm = getPackageManager();
        ImageView icon = findViewById(R.id.detailsIcon);
        try {
            appName = pm.getApplicationInfo(packageName, 0).loadLabel(pm).toString();
            icon.setImageDrawable(pm.getApplicationIcon(packageName));
        } catch (PackageManager.NameNotFoundException e) {
            finish(); // Ilova o'chirib yuborilgan.
            return;
        }
        TextView name = findViewById(R.id.detailsName);
        name.setText(appName);
        setTitle(appName); // Ekran o'quvchi sahifa nomini aytadi.

        chart = findViewById(R.id.detailsChart);
        chart.setOnDaySelectedListener(this::showDay);
        findViewById(R.id.detailsLimitButton).setOnClickListener(v ->
                LimitSheet.show(this, packageName, appName, limitStore, this::refresh));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    /** Ma'lumotni fonda qayta o'qiydi va ekranni yangilaydi. */
    private void refresh() {
        boolean allowed = usageReader.hasPermission();
        executor.execute(() -> {
            List<DayStats> loaded = allowed
                    ? usageReader.readLastDays(DAYS) : Collections.emptyList();
            runOnUiThread(() -> {
                days = loaded;
                show();
            });
        });
    }

    private long minutesOn(int index) {
        return TimeUnit.MILLISECONDS.toMinutes(days.get(index).getMillis(packageName));
    }

    private void show() {
        boolean hasUsage = !days.isEmpty();
        long today = hasUsage ? minutesOn(DAYS - 1) : 0;
        int limit = limitStore.getLimit(packageName);

        TextView todayText = findViewById(R.id.detailsToday);
        todayText.setText(TimeText.format(this, today));

        String limitText = limit == LimitStore.NO_LIMIT
                ? getString(R.string.no_limit_set)
                : getString(R.string.daily_limit, limit);
        if (limitStore.hasPending(packageName)) {
            int pending = limitStore.getPendingLimit(packageName);
            limitText = getString(R.string.limit_tomorrow, limitText, pending == LimitStore.NO_LIMIT
                    ? getString(R.string.tomorrow_no_limit)
                    : getString(R.string.tomorrow_minutes, pending));
        }
        TextView limitView = findViewById(R.id.detailsLimit);
        limitView.setText(limitText);

        View progressRow = findViewById(R.id.detailsProgressRow);
        if (limit != LimitStore.NO_LIMIT && hasUsage) {
            int percent = UsageProgress.percent(today, limit);
            UsageProgress.Level level = UsageProgress.level(percent);
            LinearProgressIndicator bar = findViewById(R.id.detailsProgress);
            bar.setIndicatorColor(StatusColors.bar(this, level));
            bar.setProgress(Math.min(100, percent));
            TextView percentText = findViewById(R.id.detailsPercent);
            percentText.setText(getString(R.string.percent, percent));
            percentText.setTextColor(StatusColors.text(this, level));
            progressRow.setVisibility(View.VISIBLE);
        } else {
            progressRow.setVisibility(View.GONE);
        }

        Button limitButton = findViewById(R.id.detailsLimitButton);
        limitButton.setText(limit == LimitStore.NO_LIMIT ? R.string.set_limit : R.string.change_limit);

        if (!hasUsage) {
            return;
        }
        long[] minutes = new long[DAYS];
        String[] labels = new String[DAYS];
        StringBuilder description = new StringBuilder();
        long weekTotal = 0;
        for (int i = 0; i < DAYS; i++) {
            minutes[i] = minutesOn(i);
            weekTotal += minutes[i];
            int daysAgo = DAYS - 1 - i;
            labels[i] = DayNames.shortLabel(this, days.get(i).dayStart, daysAgo);
            description.append(DayNames.fullName(this, days.get(i).dayStart, daysAgo))
                    .append(": ").append(TimeText.format(this, minutes[i])).append(". ");
        }
        chart.setData(minutes, labels);
        chart.setContentDescription(description);
        TextView weekText = findViewById(R.id.detailsWeekTotal);
        weekText.setText(getString(R.string.week_total_value, TimeText.format(this, weekTotal)));
        showDay(DAYS - 1);
    }

    private void showDay(int index) {
        chart.setSelected(index);
        TextView title = findViewById(R.id.detailsDayTitle);
        title.setText(DayNames.title(this, days.get(index).dayStart, DAYS - 1 - index));
        TextView total = findViewById(R.id.detailsDayTotal);
        total.setText(TimeText.format(this, minutesOn(index)));
    }
}
