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

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Orqa fonda ishlaydi: ilova ochilganda tezkor bloklash, jadvallar, ochish soni va
 * kunlik limitni tekshiradi, kerak bo'lsa to'sadi.
 * Ekrandagi matnni o'qimaydi, faqat qaysi ilovaning oynasi ochilganini biladi.
 */
public class BlockerService extends AccessibilityService {

    private static final long REFRESH_APPS = TimeUnit.MINUTES.toMillis(5);

    private HandlerThread thread;
    private Handler handler;
    private LimitStore limitStore;
    private BlockStore blockStore;
    private RuleStore ruleStore;
    private OpenCounter openCounter;
    private UsageReader usageReader;

    // Hozir oldinda turgan ilova (faqat haqiqiy ilovalar va bosh ekran). Fon oqimida o'zgaradi.
    private String foreground;
    private Set<String> launchable = new HashSet<>();
    private long launchableLoadedAt;

    private final Runnable checkTask = this::checkLimits;

    // Telefon qulfdan ochilganda yoki jadval budilnigi jiringlaganda qayta tekshiramiz.
    private final BroadcastReceiver recheckReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            checkSoon();
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        limitStore = new LimitStore(this);
        blockStore = new BlockStore(this);
        ruleStore = new RuleStore(this);
        openCounter = RuleStore.openCounter(this);
        usageReader = new UsageReader(this);
        thread = new HandlerThread("limit-checker");
        thread.start();
        handler = new Handler(thread.getLooper());

        IntentFilter filter = new IntentFilter(Intent.ACTION_USER_PRESENT);
        filter.addAction(Intent.ACTION_SCREEN_ON);
        filter.addAction(RuleAlarms.ACTION_RECHECK);
        ContextCompat.registerReceiver(this, recheckReceiver, filter,
                ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    @Override
    protected void onServiceConnected() {
        // Xizmat qayta ishga tushganda (masalan, telefon yoqilganda) budilnikni ham tiklaymiz.
        handler.post(() -> {
            RuleAlarms.reschedule(this, ruleStore.getAll());
            // Xizmat qayta ishga tushgan bo'lsa (masalan, telefon qayta yoqilgan), pomodoro
            // bildirishnomasi va budilnigini tiklaymiz.
            PomodoroAlarm.update(this, true);
        });
        checkSoon();
    }

    // Tizim har safar yangi oyna ochilganda chaqiradi.
    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getPackageName() != null) {
            String pkg = event.getPackageName().toString();
            handler.post(() -> onWindowChanged(pkg));
        }
        checkSoon();
    }

    @Override
    public void onInterrupt() {
        // To'xtatadigan ovoz yoki tebranish yo'q.
    }

    @Override
    public void onDestroy() {
        unregisterReceiver(recheckReceiver);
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

    private Set<String> launchable() {
        long now = System.currentTimeMillis();
        if (now - launchableLoadedAt > REFRESH_APPS) {
            launchable = LaunchableApps.get(this);
            launchableLoadedAt = now;
        }
        return launchable;
    }

    /**
     * Oldingi ilova almashdi. Yangi ochilish bo'lsa - ochish limitini tekshiradi va sanaydi.
     * Bildirishnomalar paneli, klaviatura kabi oynalar hisobga olinmaydi.
     */
    private void onWindowChanged(String pkg) {
        if (!launchable().contains(pkg) || pkg.equals(foreground)) {
            return;
        }
        foreground = pkg;
        if (pkg.equals(getPackageName()) || EssentialApps.get(this).contains(pkg)) {
            return;
        }
        Calendar now = Calendar.getInstance();
        List<BlockRule> rules = ruleStore.getAll();

        // Boshqa sabab bilan to'silgan bo'lsa, bu ochilish hisoblanmaydi.
        if (strictBlock(pkg, rules, now) != null) {
            return;
        }
        BlockRule exhausted = RuleEngine.exhaustedOpenRule(rules, pkg, now, openCounter);
        if (exhausted != null) {
            startActivity(BlockActivity.createRuleIntent(this, pkg,
                    RuleEngine.Block.Kind.OPEN_LIMIT, exhausted.id));
            return;
        }
        int today = LimitRules.dayKey(now);
        for (BlockRule rule : rules) {
            if (rule.opensApplyOn(now) && rule.apps.contains(pkg)) {
                openCounter.countOpen(today, rule.id);
            }
        }
    }

    /** Tezkor bloklash, pomodoro fokusi va jadvallardan eng qattig'i. To'sish kerak bo'lmasa null. */
    private RuleEngine.Block strictBlock(String pkg, List<BlockRule> rules, Calendar now) {
        List<RuleEngine.Block> blocks = new ArrayList<>();
        BlockSession session = blockStore.getActiveSession(now.getTimeInMillis());
        if (session != null && session.blocks(pkg, now.getTimeInMillis())) {
            blocks.add(new RuleEngine.Block(RuleEngine.Block.Kind.SESSION,
                    session.hasTimer() ? session.endsAt : Long.MAX_VALUE, null));
        }
        Pomodoro pomodoro = blockStore.getRunningPomodoro(now.getTimeInMillis());
        if (pomodoro != null && pomodoro.blocks(pkg, now.getTimeInMillis())) {
            blocks.add(new RuleEngine.Block(RuleEngine.Block.Kind.POMODORO,
                    pomodoro.phaseEnd(pomodoro.phaseIndex(now.getTimeInMillis())), null));
        }
        blocks.add(RuleEngine.scheduleBlock(rules, pkg, now));
        return RuleEngine.strictest(blocks);
    }

    /** Ochiq ilovalarni tekshiradi. Fon oqimida ishlaydi. */
    private void checkLimits() {
        Set<String> essential = EssentialApps.get(this);
        DayUsage usage = usageReader.hasPermission() ? usageReader.readToday() : null;
        Calendar now = Calendar.getInstance();
        List<BlockRule> rules = ruleStore.getAll();

        // 1. Tezkor bloklash va jadvallar (Usage Access bo'lmasa ham ishlaydi).
        Set<String> open = new HashSet<>();
        if (usage != null) {
            open.addAll(usage.openApps);
        }
        if (foreground != null) {
            open.add(foreground);
        }
        for (String pkg : open) {
            if (essential.contains(pkg) || pkg.equals(getPackageName())) {
                continue;
            }
            RuleEngine.Block block = strictBlock(pkg, rules, now);
            if (block != null) {
                startActivity(BlockActivity.createRuleIntent(this, pkg, block.kind, block.ruleId));
                return;
            }
        }

        // Jadval boshlanadigan yoki tugaydigan paytda qayta tekshiramiz.
        long nextCheck = Long.MAX_VALUE;
        long boundary = RuleEngine.nextBoundary(rules, now);
        if (boundary > 0) {
            nextCheck = boundary - now.getTimeInMillis() + 500;
        }
        // Pomodoro bosqichi almashadigan payt ham.
        Pomodoro pomodoro = blockStore.getRunningPomodoro(now.getTimeInMillis());
        if (pomodoro != null) {
            long phaseEnd = pomodoro.phaseEnd(pomodoro.phaseIndex(now.getTimeInMillis()));
            nextCheck = Math.min(nextCheck, phaseEnd - now.getTimeInMillis() + 500);
        }

        // 2. Kunlik limit (Usage Access kerak).
        if (usage != null) {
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
        }

        // Ilova ochiq turganda vaqt tugasa ham to'sish uchun "budilnik" qo'yamiz.
        if (nextCheck != Long.MAX_VALUE) {
            handler.postDelayed(checkTask, Math.max(1000, nextCheck));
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
