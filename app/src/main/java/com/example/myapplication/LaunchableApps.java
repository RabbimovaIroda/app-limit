package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

import java.util.HashSet;
import java.util.Set;

/**
 * Ilovalar menyusidagi ilovalar va bosh ekran (launcher) paketlari. Ochishlarni sanashda
 * kerak: bildirishnomalar paneli yoki klaviatura "ilova ochildi" deb hisoblanmasin.
 */
class LaunchableApps {

    static Set<String> get(Context context) {
        PackageManager pm = context.getPackageManager();
        Set<String> packages = new HashSet<>();
        Intent launcher = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        for (ResolveInfo info : pm.queryIntentActivities(launcher, 0)) {
            packages.add(info.activityInfo.packageName);
        }
        Intent home = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
        for (ResolveInfo info : pm.queryIntentActivities(home, 0)) {
            packages.add(info.activityInfo.packageName);
        }
        return packages;
    }
}
