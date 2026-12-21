package com.example.myapplication;

import android.graphics.drawable.Drawable;

/** Ro'yxatdagi bitta ilova haqidagi ma'lumot. */
public class AppInfo {
    final String name;
    final String packageName;
    final Drawable icon;

    AppInfo(String name, String packageName, Drawable icon) {
        this.name = name;
        this.packageName = packageName;
        this.icon = icon;
    }
}
