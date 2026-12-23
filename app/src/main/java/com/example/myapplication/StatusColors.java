package com.example.myapplication;

import android.content.Context;

import androidx.annotation.ColorInt;
import androidx.core.content.ContextCompat;

/** Holatga mos ranglar. Chiziq uchun yorqin, matn uchun o'qiladigan (kontrastli) rang. */
class StatusColors {

    @ColorInt
    static int bar(Context context, UsageProgress.Level level) {
        switch (level) {
            case HIGH:
                return ContextCompat.getColor(context, R.color.status_red);
            case MEDIUM:
                return ContextCompat.getColor(context, R.color.status_amber);
            default:
                return ContextCompat.getColor(context, R.color.status_green);
        }
    }

    @ColorInt
    static int text(Context context, UsageProgress.Level level) {
        switch (level) {
            case HIGH:
                return ContextCompat.getColor(context, R.color.status_red_text);
            case MEDIUM:
                return ContextCompat.getColor(context, R.color.status_amber_text);
            default:
                return ContextCompat.getColor(context, R.color.status_green_text);
        }
    }
}
