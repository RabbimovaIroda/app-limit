package com.example.myapplication;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.Collator;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    // Og'ir ishni ekranni qotirmasdan bajaradigan fon oqimi.
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        updateSystemBarIcons();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        RecyclerView appList = findViewById(R.id.appList);
        View progress = findViewById(R.id.progress);
        appList.setLayoutManager(new LinearLayoutManager(this));

        executor.execute(() -> {
            List<AppInfo> apps = loadApps();
            // Ekranni faqat asosiy oqimda o'zgartirish mumkin.
            runOnUiThread(() -> {
                progress.setVisibility(View.GONE);
                appList.setAdapter(new AppListAdapter(apps));
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    /** Yorug' rejimda soat va batareya belgilarini to'q, tungi rejimda oq qiladi. */
    private void updateSystemBarIcons() {
        int nightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        boolean isLight = nightMode != Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(isLight);
        controller.setAppearanceLightNavigationBars(isLight);
    }

    /** Ishga tushirish ikonkasi bor ilovalarni topib, nomi bo'yicha saralaydi. */
    private List<AppInfo> loadApps() {
        PackageManager pm = getPackageManager();
        Intent launcherIntent = new Intent(Intent.ACTION_MAIN);
        launcherIntent.addCategory(Intent.CATEGORY_LAUNCHER);

        List<AppInfo> apps = new ArrayList<>();
        Set<String> seen = new HashSet<>();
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
