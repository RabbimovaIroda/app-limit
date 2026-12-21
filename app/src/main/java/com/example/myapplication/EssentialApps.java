package com.example.myapplication;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.telecom.TelecomManager;

import java.util.HashSet;
import java.util.Set;

/** Hech qachon to'silmaydigan ilovalar: qo'ng'iroq va Sozlamalar. */
class EssentialApps {

    static Set<String> get(Context context) {
        Set<String> result = new HashSet<>();
        TelecomManager telecom = context.getSystemService(TelecomManager.class);
        if (telecom != null && telecom.getDefaultDialerPackage() != null) {
            result.add(telecom.getDefaultDialerPackage());
        }
        ComponentName settings = new Intent(Settings.ACTION_SETTINGS)
                .resolveActivity(context.getPackageManager());
        if (settings != null) {
            result.add(settings.getPackageName());
        }
        return result;
    }
}
