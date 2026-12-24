package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.transition.TransitionManager;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.divider.MaterialDividerItemDecoration;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    // "Kunlik maqsad" menyusidagi variantlar, daqiqada.
    private static final int[] GOAL_CHOICES = {GoalStore.NO_GOAL, 60, 120, 180, 240};

    private LimitStore limitStore;
    private GoalStore goalStore;
    private UsageReader usageReader;
    private AppListAdapter adapter;
    private boolean hasUsage;
    private QuickBlockPanel quickBlock;
    private RulesPanel rulesPanel;
    private StrictPanel strictPanel;
    private InsightsPanel insightsPanel;
    private ProfilePanel profilePanel;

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
            // Pastki chekka: pastki navigatsiya o'zi hisobga oladi.
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        limitStore = new LimitStore(this);
        goalStore = new GoalStore(this);
        usageReader = new UsageReader(this);
        quickBlock = new QuickBlockPanel(this);
        rulesPanel = new RulesPanel(this);
        strictPanel = new StrictPanel(this, findViewById(R.id.tabStrict), quickBlock::refresh);
        insightsPanel = new InsightsPanel(this, findViewById(R.id.tabInsights), this::openStats);
        profilePanel = new ProfilePanel(this, findViewById(R.id.tabProfile),
                this::showAccessibilityDisclosure, this::showGoalDialog);
        setUpTabs();

        // Nav bar: orqaga strelka (tizimning "Orqaga"si bilan bir xil) va "⋮" menyu.
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        toolbar.inflateMenu(R.menu.main_menu);
        toolbar.setOnMenuItemClickListener(this::onMenuItemClick);

        // "Bugun jami" kartasi bosilganda haftalik statistika ochiladi.
        View summary = findViewById(R.id.summaryCard);
        summary.setOnClickListener(v -> openStats());
        ViewCompat.replaceAccessibilityAction(summary, AccessibilityActionCompat.ACTION_CLICK,
                getString(R.string.open_stats_action), null);

        RecyclerView appList = findViewById(R.id.appList);
        appList.setLayoutManager(new LinearLayoutManager(this));
        // Qatorlar orasida ingichka chiziq, ikonka ostidan boshlanadi.
        MaterialDividerItemDecoration divider =
                new MaterialDividerItemDecoration(this, LinearLayoutManager.VERTICAL);
        divider.setDividerInsetStart(Math.round(68 * getResources().getDisplayMetrics().density));
        divider.setDividerColor(MaterialColors.getColor(appList,
                com.google.android.material.R.attr.colorSurfaceVariant));
        divider.setLastItemDecorated(false);
        appList.addItemDecoration(divider);

        View progress = findViewById(R.id.progress);
        executor.execute(() -> {
            List<AppInfo> apps = AppRepository.loadApps(this);
            // Ekranni faqat asosiy oqimda o'zgartirish mumkin.
            runOnUiThread(() -> {
                progress.setVisibility(View.GONE);
                adapter = new AppListAdapter(apps, limitStore, new AppListAdapter.Listener() {
                    @Override
                    public void onAppClick(AppInfo app) {
                        startActivity(AppDetailsActivity.createIntent(MainActivity.this, app.packageName));
                    }

                    @Override
                    public void onAddLimit(AppInfo app, int position) {
                        LimitSheet.show(MainActivity.this, app.packageName, app.name, limitStore,
                                () -> adapter.notifyItemChanged(position));
                    }
                });
                appList.setAdapter(adapter);
                TextView count = findViewById(R.id.appCount);
                count.setText(getString(R.string.apps_count, apps.size()));
            });
        });
    }

    // Ekranga har qaytganda (masalan, Sozlamalardan) ishlaydi.
    @Override
    protected void onResume() {
        super.onResume();
        boolean allowed = usageReader.hasPermission();
        updatePermissionPanel(allowed);
        quickBlock.onResume();
        rulesPanel.onResume();
        strictPanel.onResume();
        insightsPanel.refresh();
        profilePanel.refresh();

        // Fon oqimi bitta, shuning uchun bu ish ilovalar ro'yxati yuklangandan keyin bajariladi.
        executor.execute(() -> {
            DayUsage usage = allowed ? usageReader.readToday() : null;
            runOnUiThread(() -> {
                adapter.setUsage(usage);
                hasUsage = usage != null;
                updateSummary();
            });
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        quickBlock.onPause();
        rulesPanel.onPause();
        strictPanel.onPause();
    }

    /** Pastki navigatsiya: 4 ta tab. "Insights" va "Profil" keyingi bosqichlarda. */
    private void setUpTabs() {

        BottomNavigationView nav = findViewById(R.id.bottomNav);
        // "Bloklash"dan boshqa tabda "Orqaga" bosilsa, "Bloklash"ga qaytadi.
        OnBackPressedCallback backToBlocking = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                nav.setSelectedItemId(R.id.nav_blocking);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, backToBlocking);
        this.backToBlocking = backToBlocking;
        nav.setOnItemSelectedListener(item -> {
            showTab(item.getItemId());
            return true;
        });
    }

    private OnBackPressedCallback backToBlocking;

    private void showTab(int id) {
        findViewById(R.id.tabBlocking).setVisibility(id == R.id.nav_blocking ? View.VISIBLE : View.GONE);
        findViewById(R.id.tabStrict).setVisibility(id == R.id.nav_strict ? View.VISIBLE : View.GONE);
        findViewById(R.id.tabInsights).setVisibility(id == R.id.nav_insights ? View.VISIBLE : View.GONE);
        findViewById(R.id.tabProfile).setVisibility(id == R.id.nav_profile ? View.VISIBLE : View.GONE);
        backToBlocking.setEnabled(id != R.id.nav_blocking);
        if (id == R.id.nav_insights) {
            insightsPanel.refresh(); // Boshqa tabda seans boshlangan bo'lishi mumkin.
        }
        if (id == R.id.nav_profile) {
            profilePanel.refresh(); // Ruxsat holati o'zgargan bo'lishi mumkin.
        }
    }

    // Ekran qayta yaratilganda (masalan, qorong'i rejimga o'tganda) tanlangan tab
    // tiklanadi, lekin uning mazmunini ham ko'rsatish kerak.
    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        BottomNavigationView nav = findViewById(R.id.bottomNav);
        showTab(nav.getSelectedItemId());
    }

    /**
     * Accessibility sozlamalarini ochishdan oldin ruxsat nima uchun kerakligini
     * aniq tushuntiradi (Google Play talabi ham shu).
     */
    private void showAccessibilityDisclosure() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.disclosure_title)
                .setMessage(getString(R.string.disclosure_text, getString(R.string.app_name)))
                .setPositiveButton(R.string.disclosure_agree, (dialog, which) ->
                        startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    private boolean onMenuItemClick(MenuItem item) {
        if (item.getItemId() == R.id.action_goal) {
            showGoalDialog();
            return true;
        }
        if (item.getItemId() == R.id.action_stats) {
            openStats();
            return true;
        }
        return false;
    }

    private void openStats() {
        startActivity(new Intent(this, StatsActivity.class));
    }

    /** "Bugun jami" kartasi: doira, daqiqalar va holat matni. */
    private void updateSummary() {
        View card = findViewById(R.id.summaryCard);
        insightsPanel.setScreenTime(hasUsage ? adapter.getTotalMillis() : -1);
        if (!hasUsage) {
            card.setVisibility(View.GONE);
            return;
        }
        long minutes = TimeUnit.MILLISECONDS.toMinutes(adapter.getTotalMillis());
        TextView ringMinutes = findViewById(R.id.ringMinutes);
        ringMinutes.setText(String.valueOf(minutes));

        ProgressRingView ring = findViewById(R.id.progressRing);
        int goal = goalStore.getGoalMinutes();
        String status;
        if (goal == GoalStore.NO_GOAL) {
            ring.setProgress(0, MaterialColors.getColor(ring, androidx.appcompat.R.attr.colorPrimary));
            status = getString(R.string.no_goal);
        } else {
            int percent = UsageProgress.percent(minutes, goal);
            ring.setProgress(percent / 100f, StatusColors.bar(this, UsageProgress.level(percent)));
            status = minutes <= goal
                    ? getString(R.string.goal_left, percent, TimeText.format(this, goal - minutes))
                    : getString(R.string.goal_over, TimeText.format(this, minutes - goal));
        }
        TextView statusView = findViewById(R.id.summaryStatus);
        statusView.setText(status);
        card.setContentDescription(
                getString(R.string.summary_description, TimeText.format(this, minutes), status));
        card.setVisibility(View.VISIBLE);
    }

    /** Yetishmayotgan birinchi ruxsatni so'raydi. Hammasi berilsa, banner animatsiya bilan yo'qoladi. */
    private void updatePermissionPanel(boolean usageAllowed) {
        View panel = findViewById(R.id.permissionPanel);
        if (usageAllowed && BlockerService.isEnabled(this)) {
            if (panel.getVisibility() == View.VISIBLE) {
                // Ustundagi o'zgarishni silliq ko'rsatadi. "Animatsiyalarni o'chirish"
                // yoqilgan telefonda Android uni o'zi darhol bajaradi.
                TransitionManager.beginDelayedTransition((ViewGroup) findViewById(R.id.contentColumn));
                panel.setVisibility(View.GONE);
            }
            return;
        }
        int text = usageAllowed ? R.string.accessibility_text : R.string.permission_text;
        String settingsPage = usageAllowed
                ? Settings.ACTION_ACCESSIBILITY_SETTINGS
                : Settings.ACTION_USAGE_ACCESS_SETTINGS;

        TextView permissionText = findViewById(R.id.permissionText);
        permissionText.setText(getString(text, getString(R.string.app_name)));
        findViewById(R.id.permissionButton).setOnClickListener(v -> {
            if (usageAllowed) {
                showAccessibilityDisclosure();
            } else {
                startActivity(new Intent(settingsPage));
            }
        });
        panel.setVisibility(View.VISIBLE);
    }

    /** "⋮ → Kunlik maqsad": doira shu maqsadga nisbatan to'ladi. */
    private void showGoalDialog() {
        int current = goalStore.getGoalMinutes();
        String[] labels = new String[GOAL_CHOICES.length];
        int selected = 0;
        for (int i = 0; i < GOAL_CHOICES.length; i++) {
            labels[i] = GOAL_CHOICES[i] == GoalStore.NO_GOAL
                    ? getString(R.string.goal_none)
                    : getString(R.string.goal_hours, GOAL_CHOICES[i] / 60);
            if (GOAL_CHOICES[i] == current) {
                selected = i;
            }
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.goal_title)
                .setSingleChoiceItems(labels, selected, (dialog, which) -> {
                    goalStore.setGoalMinutes(GOAL_CHOICES[which]);
                    updateSummary();
                    profilePanel.refresh();
                    dialog.dismiss();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
