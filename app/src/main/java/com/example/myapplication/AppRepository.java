package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.content.pm.ResolveInfo;

import java.text.Collator;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Ekranda ko'rsatiladigan ilovalar ro'yxati. Bosh ekran ham, statistika ham shuni ishlatadi. */
class AppRepository {

    /** Ishga tushirish ikonkasi bor ilovalarni topib, nomi bo'yicha saralaydi. Sekin: fonda chaqiring. */
    static List<AppInfo> loadApps(Context context) {
        PackageManager pm = context.getPackageManager();
        Intent launcherIntent = new Intent(Intent.ACTION_MAIN);
        launcherIntent.addCategory(Intent.CATEGORY_LAUNCHER);

        List<AppInfo> apps = new ArrayList<>();
        // Qo'ng'iroq va Sozlamalarga limit qo'yilmaydi, ro'yxatda ham ko'rsatmaymiz.
        Set<String> seen = new HashSet<>(EssentialApps.get(context));
        seen.add(context.getPackageName()); // O'zimizning ilovani ko'rsatmaymiz.

        for (ResolveInfo info : pm.queryIntentActivities(launcherIntent, 0)) {
            String packageName = info.activityInfo.packageName;
            // Bitta ilovaning bir nechta ikonkasi bo'lsa, faqat birinchisini olamiz.
            if (seen.add(packageName)) {
                ApplicationInfo appInfo = info.activityInfo.applicationInfo;
                String name = appInfo.loadLabel(pm).toString();
                // Ilova toifasi Android 8 dan boshlab bor.
                AppCategory category = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                        ? AppCategory.fromAndroid(appInfo.category) : AppCategory.OTHER;
                apps.add(new AppInfo(name, packageName, info.loadIcon(pm), category));
            }
        }

        Collator collator = Collator.getInstance();
        apps.sort((a, b) -> collator.compare(a.name, b.name));
        return apps;
    }
}
