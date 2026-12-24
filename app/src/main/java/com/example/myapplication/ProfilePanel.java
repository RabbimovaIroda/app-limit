package com.example.myapplication;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.pm.PackageInfoCompat;

/** "Profil" tabi: ruxsatlar holati, kunlik maqsad va ilova haqida. */
class ProfilePanel {

    private final AppCompatActivity activity;
    private final View root;
    private final UsageReader usageReader;
    private final GoalStore goalStore;

    /**
     * @param showAccessibility Accessibility uchun avval tushuntirish oynasini ko'rsatadi
     * @param showGoal          kunlik maqsad tanlash oynasi
     */
    ProfilePanel(AppCompatActivity activity, View root, Runnable showAccessibility, Runnable showGoal) {
        this.activity = activity;
        this.root = root;
        this.usageReader = new UsageReader(activity);
        this.goalStore = new GoalStore(activity);

        setUpRow(R.id.permUsage, R.string.profile_usage, R.string.profile_usage_reason,
                v -> open(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));
        setUpRow(R.id.permAccessibility, R.string.profile_accessibility,
                R.string.profile_accessibility_reason, v -> showAccessibility.run());
        setUpRow(R.id.permNotifications, R.string.profile_notifications,
                R.string.profile_notifications_reason, v -> open(notificationSettings()));
        setUpRow(R.id.permBattery, R.string.profile_battery, R.string.profile_battery_reason,
                v -> open(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)));
        root.findViewById(R.id.profileGoalButton).setOnClickListener(v -> showGoal.run());

        TextView version = root.findViewById(R.id.profileVersion);
        version.setText(activity.getString(R.string.profile_version,
                activity.getString(R.string.app_name), versionName(), versionCode()));
    }

    private void setUpRow(int rowId, int title, int reason, View.OnClickListener onClick) {
        View row = root.findViewById(rowId);
        TextView titleView = row.findViewById(R.id.permTitle);
        titleView.setText(title);
        TextView reasonView = row.findViewById(R.id.permReason);
        reasonView.setText(reason);
        Button button = row.findViewById(R.id.permButton);
        button.setContentDescription(activity.getString(R.string.profile_allow_description,
                activity.getString(title)));
        button.setOnClickListener(onClick);
    }

    private Intent notificationSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, activity.getPackageName());
        }
        return new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", activity.getPackageName(), null));
    }

    /** Ba'zi telefonlarda sozlamalar sahifasi bo'lmasligi mumkin: unda ilova sahifasini ochamiz. */
    private void open(Intent intent) {
        try {
            activity.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            activity.startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", activity.getPackageName(), null)));
        }
    }

    private String versionName() {
        PackageInfo info = packageInfo();
        return info == null || info.versionName == null ? "?" : info.versionName;
    }

    private long versionCode() {
        PackageInfo info = packageInfo();
        return info == null ? 0 : PackageInfoCompat.getLongVersionCode(info);
    }

    private PackageInfo packageInfo() {
        try {
            return activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
        } catch (PackageManager.NameNotFoundException e) {
            return null;
        }
    }

    private boolean notificationsAllowed() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(activity, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        return NotificationManagerCompat.from(activity).areNotificationsEnabled();
    }

    private boolean batteryUnrestricted() {
        PowerManager power = activity.getSystemService(PowerManager.class);
        return power.isIgnoringBatteryOptimizations(activity.getPackageName());
    }

    /** Sozlamalardan qaytganda holatlar yangilanadi. */
    void refresh() {
        showRow(R.id.permUsage, R.string.profile_usage, usageReader.hasPermission(), true);
        showRow(R.id.permAccessibility, R.string.profile_accessibility, BlockerService.isEnabled(activity), true);
        showRow(R.id.permNotifications, R.string.profile_notifications, notificationsAllowed(), false);
        showRow(R.id.permBattery, R.string.profile_battery, batteryUnrestricted(), false);

        int goal = goalStore.getGoalMinutes();
        TextView goalView = root.findViewById(R.id.profileGoal);
        goalView.setText(goal == GoalStore.NO_GOAL
                ? activity.getString(R.string.goal_none)
                : activity.getString(R.string.goal_hours, goal / 60));
    }

    /** {@code required} - usiz ilova asosiy ishini qila olmaydi (qizil), aks holda tavsiya (sariq). */
    private void showRow(int rowId, int title, boolean granted, boolean required) {
        View row = root.findViewById(rowId);
        TextView status = row.findViewById(R.id.permStatus);
        int text = granted ? R.string.profile_granted
                : required ? R.string.profile_required : R.string.profile_recommended;
        status.setText(text);
        status.setTextColor(ContextCompat.getColor(activity, granted ? R.color.status_green_text
                : required ? R.color.status_red_text : R.color.status_amber_text));
        row.findViewById(R.id.permButton).setVisibility(granted ? View.GONE : View.VISIBLE);
        TextView reason = row.findViewById(R.id.permReason);
        row.findViewById(R.id.permInfo).setContentDescription(activity.getString(
                R.string.profile_row_description, activity.getString(title), reason.getText(),
                activity.getString(text)));
    }
}
