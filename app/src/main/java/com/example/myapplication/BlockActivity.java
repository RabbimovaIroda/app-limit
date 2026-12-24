package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * To'silgan ilova ustida chiqadigan oyna. Sababi to'rt xil: kunlik limit tugagan,
 * tezkor bloklash, jadval yoki bugungi ochishlar tugagan.
 */
public class BlockActivity extends AppCompatActivity {

    private static final String EXTRA_PACKAGE = "package";
    private static final String EXTRA_KIND = "kind";    // RuleEngine.Block.Kind nomi; yo'q bo'lsa - kunlik limit
    private static final String EXTRA_RULE = "rule";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = this::showApp;

    /** Kunlik limit tugagan ilova uchun. */
    static Intent createIntent(Context context, String packageName) {
        return new Intent(context, BlockActivity.class)
                .putExtra(EXTRA_PACKAGE, packageName)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    }

    /** Tezkor bloklash, jadval yoki ochish limiti uchun. */
    static Intent createRuleIntent(Context context, String packageName,
                                   RuleEngine.Block.Kind kind, String ruleId) {
        return createIntent(context, packageName)
                .putExtra(EXTRA_KIND, kind.name())
                .putExtra(EXTRA_RULE, ruleId);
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

    // Oyna har ko'ringanda ishlaydi, shuning uchun qolgan vaqt eskirmaydi.
    @Override
    protected void onResume() {
        super.onResume();
        showApp();
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(tick);
    }

    private void showApp() {
        handler.removeCallbacks(tick);
        String packageName = getIntent().getStringExtra(EXTRA_PACKAGE);
        String kind = getIntent().getStringExtra(EXTRA_KIND);
        PackageManager pm = getPackageManager();
        ImageView icon = findViewById(R.id.blockIcon);
        icon.setImageDrawable(getAppIcon(pm, packageName));
        String appName = getAppName(pm, packageName);

        if (RuleEngine.Block.Kind.SESSION.name().equals(kind)) {
            showSession(appName);
        } else if (RuleEngine.Block.Kind.POMODORO.name().equals(kind)) {
            showPomodoro(appName);
        } else if (RuleEngine.Block.Kind.SCHEDULE.name().equals(kind)) {
            showSchedule(appName);
        } else if (RuleEngine.Block.Kind.OPEN_LIMIT.name().equals(kind)) {
            showOpenLimit(appName);
        } else {
            showDailyLimit(packageName, appName);
        }
    }

    private void setTexts(int title, String message, String time, int button) {
        TextView titleView = findViewById(R.id.blockTitle);
        titleView.setText(title);
        TextView messageView = findViewById(R.id.blockMessage);
        messageView.setText(message);
        TextView timeView = findViewById(R.id.blockTimeLeft);
        timeView.setText(time);
        Button buttonView = findViewById(R.id.homeButton);
        buttonView.setText(button);
    }

    private String untilMidnight() {
        long minutesLeft = LimitRules.minutesUntilMidnight(Calendar.getInstance());
        return getString(R.string.time_until_tomorrow, TimeText.format(this, minutesLeft));
    }

    /** Vaqt tugaganda ekranni yangilash (yoki yopish) uchun keyingi tekshiruv. */
    private void tickIn(long millisLeft) {
        handler.postDelayed(tick, Math.min(TimeUnit.SECONDS.toMillis(20), millisLeft + 500));
    }

    private void showDailyLimit(String packageName, String appName) {
        int limit = new LimitStore(this).getLimit(packageName);
        setTexts(R.string.block_title, getString(R.string.block_message, appName, limit),
                untilMidnight(), R.string.block_button);
    }

    private void showSession(String appName) {
        long now = System.currentTimeMillis();
        BlockSession session = new BlockStore(this).getActiveSession(now);
        if (session == null) { // Sessiya tugagan yoki to'xtatilgan: ilova endi ochiq.
            finish();
            return;
        }
        String time = session.hasTimer()
                ? getString(R.string.session_block_left, ShortTime.format(this, session.remainingMillis(now)))
                : getString(R.string.session_block_manual);
        setTexts(R.string.session_block_title, getString(R.string.session_block_message, appName),
                time, R.string.session_block_button);
        if (session.hasTimer()) {
            tickIn(session.remainingMillis(now));
        }
    }

    private void showPomodoro(String appName) {
        long now = System.currentTimeMillis();
        Pomodoro pomodoro = new BlockStore(this).getRunningPomodoro(now);
        int index = pomodoro == null ? -1 : pomodoro.phaseIndex(now);
        if (index < 0 || Pomodoro.phaseOf(index) != Pomodoro.Phase.FOCUS) {
            finish(); // Tanaffus boshlandi yoki pomodoro tugadi: ilova ochiq.
            return;
        }
        long left = pomodoro.phaseEnd(index) - now;
        boolean last = pomodoro.isLastFocus(index);
        setTexts(R.string.pomo_block_title,
                getString(last ? R.string.pomo_block_message_last : R.string.pomo_block_message, appName),
                getString(last ? R.string.pomo_block_until_end : R.string.pomo_block_until_break,
                        ShortTime.format(this, left)),
                R.string.session_block_button);
        tickIn(left);
    }

    private void showSchedule(String appName) {
        Calendar now = Calendar.getInstance();
        BlockRule rule = new RuleStore(this).get(getIntent().getStringExtra(EXTRA_RULE));
        long until = rule == null ? -1 : rule.activeUntil(now);
        if (rule == null || !rule.isWorking(now.getTimeInMillis()) || until < 0) {
            finish(); // Jadval tugagan, o'chirilgan yoki to'xtatilgan.
            return;
        }
        Calendar end = Calendar.getInstance();
        end.setTimeInMillis(until);
        String endText = String.format(Locale.ROOT, "%02d:%02d",
                end.get(Calendar.HOUR_OF_DAY), end.get(Calendar.MINUTE));
        setTexts(R.string.session_block_title,
                getString(R.string.schedule_block_message, appName, rule.name),
                getString(R.string.schedule_block_until, endText), R.string.session_block_button);
        tickIn(until - now.getTimeInMillis());
    }

    private void showOpenLimit(String appName) {
        BlockRule rule = new RuleStore(this).get(getIntent().getStringExtra(EXTRA_RULE));
        String name = rule == null ? "" : rule.name;
        int max = rule == null ? 0 : rule.maxOpens;
        setTexts(R.string.opens_block_title,
                getString(R.string.opens_block_message, appName, name, max),
                untilMidnight(), R.string.session_block_button);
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
