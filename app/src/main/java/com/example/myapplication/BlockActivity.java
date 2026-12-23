package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import java.util.Calendar;

/** Limiti tugagan ilova ustida chiqadigan "Bugungi limit tugadi" oynasi. */
public class BlockActivity extends AppCompatActivity {

    private static final String EXTRA_PACKAGE = "package";

    static Intent createIntent(Context context, String packageName) {
        return new Intent(context, BlockActivity.class)
                .putExtra(EXTRA_PACKAGE, packageName)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_block);
        useWhiteBarIcons();

        findViewById(R.id.homeButton).setOnClickListener(v -> goHome());
        // "Orqaga" to'silgan ilovaga emas, bosh ekranga olib boradi.
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                goHome();
            }
        });
    }

    // Oyna ochiq turganda boshqa ilova to'silsa, yangi ma'lumotni olamiz.
    // Undan keyin onResume ishlaydi va ekranni yangilaydi.
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
    }

    // Oyna har ko'ringanda ishlaydi, shuning uchun "Ertagacha" vaqti eskirmaydi.
    @Override
    protected void onResume() {
        super.onResume();
        showApp();
    }

    private void showApp() {
        String packageName = getIntent().getStringExtra(EXTRA_PACKAGE);
        int limit = new LimitStore(this).getLimit(packageName);
        PackageManager pm = getPackageManager();

        TextView message = findViewById(R.id.blockMessage);
        message.setText(getString(R.string.block_message, getAppName(pm, packageName), limit));

        ImageView icon = findViewById(R.id.blockIcon);
        icon.setImageDrawable(getAppIcon(pm, packageName));

        long minutesLeft = LimitRules.minutesUntilMidnight(Calendar.getInstance());
        TextView timeLeft = findViewById(R.id.blockTimeLeft);
        timeLeft.setText(getString(R.string.time_until_tomorrow,
                TimeText.format(this, minutesLeft)));
    }

    private static String getAppName(PackageManager pm, String packageName) {
        try {
            return pm.getApplicationInfo(packageName, 0).loadLabel(pm).toString();
        } catch (PackageManager.NameNotFoundException e) {
            return packageName;
        }
    }

    /** Ilova ikonkasi. Topilmasa (masalan, o'chirilgan bo'lsa), oddiy Android ikonkasi. */
    private static Drawable getAppIcon(PackageManager pm, String packageName) {
        try {
            return pm.getApplicationIcon(packageName);
        } catch (PackageManager.NameNotFoundException e) {
            return pm.getDefaultActivityIcon();
        }
    }

    /** Fon har doim to'q ko'k, shuning uchun soat va batareya belgilari doim oq. */
    private void useWhiteBarIcons() {
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(
                getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(false);
        controller.setAppearanceLightNavigationBars(false);
    }

    private void goHome() {
        startActivity(new Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_HOME)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        finish();
    }
}
