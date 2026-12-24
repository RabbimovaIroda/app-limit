package com.example.myapplication;

import static org.junit.Assert.assertEquals;

import android.content.pm.ApplicationInfo;

import org.junit.Test;

public class AppCategoryTest {

    @Test
    public void androidCategoriesMapToGroups() {
        assertEquals(AppCategory.SOCIAL, AppCategory.fromAndroid(ApplicationInfo.CATEGORY_SOCIAL));
        assertEquals(AppCategory.UTILITIES, AppCategory.fromAndroid(ApplicationInfo.CATEGORY_MAPS));
        assertEquals(AppCategory.UTILITIES, AppCategory.fromAndroid(ApplicationInfo.CATEGORY_PRODUCTIVITY));
        assertEquals(AppCategory.ENTERTAINMENT, AppCategory.fromAndroid(ApplicationInfo.CATEGORY_VIDEO));
        assertEquals(AppCategory.ENTERTAINMENT, AppCategory.fromAndroid(ApplicationInfo.CATEGORY_GAME));
        assertEquals(AppCategory.OTHER, AppCategory.fromAndroid(ApplicationInfo.CATEGORY_NEWS));
        assertEquals(AppCategory.OTHER, AppCategory.fromAndroid(ApplicationInfo.CATEGORY_UNDEFINED));
    }
}
