package com.example.myapplication;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.HandlerThread;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityManager;

import androidx.core.content.ContextCompat;

import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Orqa fonda ishlaydi: ilova ochilganda limitni tekshiradi, tugagan bo'lsa to'sadi.
 * Ekrandagi matnni o'qimaydi, faqat oyna almashganini biladi.
 */
public class BlockerService extends AccessibilityService {

    private HandlerThread thread;
    private Handler handler;
    private LimitStore limitStore;
    private UsageReader usageReader;

    private final Runnable checkTask = this::checkLimits;

    // Telefon qulfdan ochilganda ilova yana ekranda bo'lishi mumkin.
    private final BroadcastReceiver screenReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            checkSoon();
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        limitStore = new LimitStore(this);
        usageReader = new UsageReader(this);
        thread = new HandlerThread("limit-checker");
        thread.start();
        handler = new Handler(thread.getLooper());

        IntentFilter filter = new IntentFilter(Intent.ACTION_USER_PRESENT);
        filter.addAction(Intent.ACTION_SCREEN_ON);
        ContextCompat.registerReceiver(this, screenReceiver, filter,
                ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    @Override
    protected void onServiceConnected() {
        checkSoon();
    }

    // Tizim har safar yangi oyna ochilganda chaqiradi.
    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        checkSoon();
    }

    @Override
    public void onInterrupt() {
        // To'xtatadigan ovoz yoki tebranish yo'q.
    }

    @Override
    public void onDestroy() {
        unregisterReceiver(screenReceiver);
        handler.removeCallbacksAndMessages(null);
        thread.quitSafely();
        super.onDestroy();
    }

    /** Tizim jurnali biroz kechikishi mumkin, shuning uchun ikki marta tekshiramiz. */
    private void checkSoon() {
        handler.removeCallbacks(checkTask);
        handler.postDelayed(checkTask, 200);
        handler.postDelayed(checkTask, 1500);
    }

    /** Ochiq ilovalarning limitini tekshiradi. Fon oqimida ishlaydi. */
    private void checkLimits() {
        if (!usageReader.hasPermission()) {
            return;
        }
        DayUsage usage = usageReader.readToday();
        Set<String> essential = EssentialApps.get(this);
        long nextCheck = Long.MAX_VALUE;

        for (String packageName : usage.openApps) {
            int limit = limitStore.getLimit(packageName);
            if (limit == LimitStore.NO_LIMIT || essential.contains(packageName)) {
                continue;
            }
            long remaining = TimeUnit.MINUTES.toMillis(limit) - usage.getMillis(packageName);
            if (remaining <= 0) {
                startActivity(BlockActivity.createIntent(this, packageName));
                return;
            }
            nextCheck = Math.min(nextCheck, remaining);
        }

        // Ilova ochiq turganda vaqt tugasa ham to'sish uchun "budilnik" qo'yamiz.
        if (nextCheck != Long.MAX_VALUE) {
            handler.postDelayed(checkTask, nextCheck);
        }
    }

    /** Foydalanuvchi bu xizmatni Sozlamalarda yoqqanmi? */
    static boolean isEnabled(Context context) {
        AccessibilityManager manager = context.getSystemService(AccessibilityManager.class);
        for (AccessibilityServiceInfo info : manager.getEnabledAccessibilityServiceList(
                AccessibilityServiceInfo.FEEDBACK_ALL_MASK)) {
            if (info.getResolveInfo().serviceInfo.packageName.equals(context.getPackageName())) {
                return true;
            }
        }
        return false;
    }
}
