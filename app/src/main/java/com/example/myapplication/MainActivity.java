package com.example.myapplication;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.Collator;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    // Tanlash mumkin bo'lgan limitlar, daqiqada.
    private static final int[] LIMIT_CHOICES = {LimitStore.NO_LIMIT, 30, 60, 120};

    private LimitStore limitStore;
    private UsageReader usageReader;
    private AppListAdapter adapter;

    // Og'ir ishni ekranni qotirmasdan bajaradigan fon oqimi.
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        SystemBars.updateIcons(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        limitStore = new LimitStore(this);
        usageReader = new UsageReader(this);

        RecyclerView appList = findViewById(R.id.appList);
        View progress = findViewById(R.id.progress);
        appList.setLayoutManager(new LinearLayoutManager(this));

        executor.execute(() -> {
            List<AppInfo> apps = loadApps();
            // Ekranni faqat asosiy oqimda o'zgartirish mumkin.
            runOnUiThread(() -> {
                progress.setVisibility(View.GONE);
                adapter = new AppListAdapter(apps, limitStore, this::showLimitDialog);
                appList.setAdapter(adapter);
            });
        });
    }

    // Ekranga har qaytganda (masalan, Sozlamalardan) ishlaydi.
    @Override
    protected void onResume() {
        super.onResume();
        boolean allowed = usageReader.hasPermission();
        updatePermissionPanel(allowed);

        // Fon oqimi bitta, shuning uchun bu ish ilovalar ro'yxati yuklangandan keyin bajariladi.
        executor.execute(() -> {
            DayUsage usage = allowed ? usageReader.readToday() : null;
            runOnUiThread(() -> {
                adapter.setUsage(usage);
                updateSummary(usage != null);
            });
        });
    }

    /** Tepadagi "Bugun jami" kartasini to'ldiradi. Vaqtni bilmasak, kartani yashiradi. */
    private void updateSummary(boolean hasUsage) {
        View card = findViewById(R.id.summaryCard);
        if (!hasUsage) {
            card.setVisibility(View.GONE);
            return;
        }
        long totalMinutes = TimeUnit.MILLISECONDS.toMinutes(adapter.getTotalMillis());
        TextView totalTime = findViewById(R.id.totalTime);
        totalTime.setText(TimeText.format(this, totalMinutes));
        card.setVisibility(View.VISIBLE);
    }

    /** Yetishmayotgan birinchi ruxsatni so'raydi. Hammasi yoqilgan bo'lsa, panelni yashiradi. */
    private void updatePermissionPanel(boolean usageAllowed) {
        View panel = findViewById(R.id.permissionPanel);
        if (usageAllowed && BlockerService.isEnabled(this)) {
            panel.setVisibility(View.GONE);
            return;
        }
        int text = usageAllowed ? R.string.accessibility_text : R.string.permission_text;
        String settingsPage = usageAllowed
                ? Settings.ACTION_ACCESSIBILITY_SETTINGS
                : Settings.ACTION_USAGE_ACCESS_SETTINGS;

        TextView permissionText = findViewById(R.id.permissionText);
        permissionText.setText(getString(text, getString(R.string.app_name)));
        findViewById(R.id.permissionButton).setOnClickListener(v ->
                startActivity(new Intent(settingsPage)));
        panel.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    /** Bosilgan ilova uchun limit tanlash oynasini ochadi. */
    private void showLimitDialog(AppInfo app, int position) {
        int currentLimit = limitStore.getLimit(app.packageName);
        String[] labels = new String[LIMIT_CHOICES.length];
        int selected = 0;
        for (int i = 0; i < LIMIT_CHOICES.length; i++) {
            int minutes = LIMIT_CHOICES[i];
            labels[i] = minutes == LimitStore.NO_LIMIT
                    ? getString(R.string.no_limit)
                    : getString(R.string.limit_minutes, minutes);
            if (minutes == currentLimit) {
                selected = i;
            }
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle(app.name)
                .setSingleChoiceItems(labels, selected, (dialog, which) -> {
                    boolean appliedNow = limitStore.requestLimit(app.packageName, LIMIT_CHOICES[which]);
                    if (!appliedNow) {
                        Toast.makeText(this, R.string.limit_saved_tomorrow, Toast.LENGTH_LONG).show();
                    }
                    adapter.notifyItemChanged(position); // Faqat shu qatorni yangilaymiz.
                    dialog.dismiss();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /** Ishga tushirish ikonkasi bor ilovalarni topib, nomi bo'yicha saralaydi. */
    private List<AppInfo> loadApps() {
        PackageManager pm = getPackageManager();
        Intent launcherIntent = new Intent(Intent.ACTION_MAIN);
        launcherIntent.addCategory(Intent.CATEGORY_LAUNCHER);

        List<AppInfo> apps = new ArrayList<>();
        // Qo'ng'iroq va Sozlamalarga limit qo'yilmaydi, ro'yxatda ham ko'rsatmaymiz.
        Set<String> seen = new HashSet<>(EssentialApps.get(this));
        seen.add(getPackageName()); // O'zimizning ilovani ko'rsatmaymiz.

        for (ResolveInfo info : pm.queryIntentActivities(launcherIntent, 0)) {
            String packageName = info.activityInfo.packageName;
            // Bitta ilovaning bir nechta ikonkasi bo'lsa, faqat birinchisini olamiz.
            if (seen.add(packageName)) {
                String name = info.activityInfo.applicationInfo.loadLabel(pm).toString();
                apps.add(new AppInfo(name, packageName, info.loadIcon(pm)));
            }
        }

        Collator collator = Collator.getInstance();
        apps.sort((a, b) -> collator.compare(a.name, b.name));
        return apps;
    }
}
