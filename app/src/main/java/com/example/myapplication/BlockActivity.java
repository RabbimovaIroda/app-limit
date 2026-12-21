package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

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
        SystemBars.updateIcons(this);
        showApp();

        findViewById(R.id.homeButton).setOnClickListener(v -> goHome());
        // "Orqaga" to'silgan ilovaga emas, bosh ekranga olib boradi.
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                goHome();
            }
        });
    }

    // Oyna ochiq turganda boshqa ilova to'silsa, matnni yangilaymiz.
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        showApp();
    }

    private void showApp() {
        String packageName = getIntent().getStringExtra(EXTRA_PACKAGE);
        int limit = new LimitStore(this).getLimit(packageName);
        TextView message = findViewById(R.id.blockMessage);
        message.setText(getString(R.string.block_message, getAppName(packageName), limit));
    }

    private String getAppName(String packageName) {
        PackageManager pm = getPackageManager();
        try {
            return pm.getApplicationInfo(packageName, 0).loadLabel(pm).toString();
        } catch (PackageManager.NameNotFoundException e) {
            return packageName;
        }
    }

    private void goHome() {
        startActivity(new Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_HOME)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        finish();
    }
}
