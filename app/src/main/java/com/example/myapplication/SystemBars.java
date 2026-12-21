package com.example.myapplication;

import android.app.Activity;
import android.content.res.Configuration;

import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

/** Ikkala ekran uchun umumiy: soat va batareya belgilarining rangi. */
class SystemBars {

    /** Yorug' rejimda belgilarni to'q, tungi rejimda oq qiladi. */
    static void updateIcons(Activity activity) {
        int nightMode = activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        boolean isLight = nightMode != Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(
                activity.getWindow(), activity.getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(isLight);
        controller.setAppearanceLightNavigationBars(isLight);
    }
}
