package com.example.myapplication;

import android.graphics.drawable.Drawable;

/** Ro'yxatdagi bitta ilova haqidagi ma'lumot. */
public class AppInfo {
    final String name;
    final String packageName;
    final Drawable icon;
    final AppCategory category; // Statistikadagi rangli guruh

    AppInfo(String name, String packageName, Drawable icon, AppCategory category) {
        this.name = name;
        this.packageName = packageName;
        this.icon = icon;
        this.category = category;
    }
}
