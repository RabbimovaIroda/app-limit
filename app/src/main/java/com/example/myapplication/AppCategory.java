package com.example.myapplication;

import android.content.pm.ApplicationInfo;

/**
 * Statistika uchun 4 ta guruh. Ilovaning toifasini uning o'zi e'lon qiladi
 * (Android 8+): masalan, YouTube "video", Maps "xarita". E'lon qilmaganlari "Boshqa"ga tushadi.
 */
enum AppCategory {
    SOCIAL(R.string.category_social, R.color.cat_social),
    UTILITIES(R.string.category_utilities, R.color.cat_utilities),
    ENTERTAINMENT(R.string.category_entertainment, R.color.cat_entertainment),
    OTHER(R.string.category_other, R.color.cat_other);

    final int nameRes;
    final int colorRes;

    AppCategory(int nameRes, int colorRes) {
        this.nameRes = nameRes;
        this.colorRes = colorRes;
    }

    /** Android'ning toifasini ({@code ApplicationInfo.category}) bizning guruhga aylantiradi. */
    static AppCategory fromAndroid(int category) {
        switch (category) {
            case ApplicationInfo.CATEGORY_SOCIAL:
                return SOCIAL;
            case ApplicationInfo.CATEGORY_PRODUCTIVITY:
            case ApplicationInfo.CATEGORY_MAPS:
            case ApplicationInfo.CATEGORY_ACCESSIBILITY:
                return UTILITIES;
            case ApplicationInfo.CATEGORY_GAME:
            case ApplicationInfo.CATEGORY_VIDEO:
            case ApplicationInfo.CATEGORY_AUDIO:
            case ApplicationInfo.CATEGORY_IMAGE:
                return ENTERTAINMENT;
            default:
                return OTHER;
        }
    }
}
