package com.example.myapplication;

import android.content.res.ColorStateList;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.ColorUtils;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Calendar;
import java.util.List;
import java.util.concurrent.TimeUnit;

/** Bosh ekrandagi "Jadvallar" bo'limi: kartalar, "+ Qo'shish" va "..." menyusi. */
class RulesPanel {

    private static final long TICK = TimeUnit.SECONDS.toMillis(30);

    private final AppCompatActivity activity;
    private final RuleStore store;
    private final OpenCounter counter;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = this::refreshAndTick;

    RulesPanel(AppCompatActivity activity) {
        this.activity = activity;
        this.store = new RuleStore(activity);
        this.counter = RuleStore.openCounter(activity);
        activity.findViewById(R.id.rulesAdd).setOnClickListener(v ->
                activity.startActivity(RuleEditorActivity.createIntent(activity, null)));
    }

    void onResume() {
        refreshAndTick();
    }

    void onPause() {
        handler.removeCallbacks(tick);
    }

    private void refreshAndTick() {
        refresh();
        handler.removeCallbacks(tick);
        handler.postDelayed(tick, TICK); // "Faol" holati soat bo'yicha o'zgaradi.
    }

    void refresh() {
        ViewGroup list = activity.findViewById(R.id.rulesList);
        list.removeAllViews();
        List<BlockRule> rules = store.getAll();
        activity.findViewById(R.id.rulesEmpty).setVisibility(rules.isEmpty() ? View.VISIBLE : View.GONE);
        LayoutInflater inflater = LayoutInflater.from(activity);
        for (BlockRule rule : rules) {
            View card = inflater.inflate(R.layout.item_rule, list, false);
            bind(card, rule);
            list.addView(card);
        }
    }

    private void bind(View view, BlockRule rule) {
        MaterialCardView card = (MaterialCardView) view;
        Calendar now = Calendar.getInstance();
        long nowMillis = now.getTimeInMillis();

        // Holat va asosiy matn.
        boolean active;
        String status;
        int badgeText;
        if (!rule.enabled) {
            active = false;
            badgeText = R.string.rule_badge_off;
            status = summary(rule);
        } else if (rule.pausedUntil > nowMillis) {
            active = false;
            badgeText = R.string.rule_badge_paused;
            status = activity.getString(R.string.rule_paused_until, RuleText.time(rule.pausedUntil));
        } else if (rule.type == BlockRule.Type.SCHEDULE) {
            active = rule.isScheduleActiveAt(now);
            badgeText = active ? R.string.rule_badge_active : R.string.rule_badge_waiting;
            if (active) {
                status = activity.getString(R.string.rule_active_until, RuleText.time(rule.activeUntil(now)));
            } else {
                long next = rule.nextStart(now);
                status = next < 0 ? activity.getString(R.string.rule_never)
                        : activity.getString(R.string.rule_next_start,
                        RuleText.dayName(activity, next), RuleText.time(next));
            }
        } else {
            active = rule.opensApplyOn(now);
            badgeText = active ? R.string.rule_badge_active : R.string.rule_badge_waiting;
            int left = counter.remaining(RuleStore.today(), rule);
            status = left > 0
                    ? activity.getString(R.string.rule_opens_left, left, rule.maxOpens)
                    : activity.getString(R.string.rule_opens_done);
        }

        TextView badge = view.findViewById(R.id.ruleBadge);
        badge.setText(badgeText);
        int accent = MaterialColors.getColor(view, androidx.appcompat.R.attr.colorPrimary);
        int gray = MaterialColors.getColor(view, com.google.android.material.R.attr.colorOnSurfaceVariant);
        badge.setTextColor(active ? accent : gray);
        badge.setBackgroundTintList(ColorStateList.valueOf(
                ColorUtils.setAlphaComponent(active ? accent : gray, 36)));
        // Faol karta ko'k chegara bilan ajralib turadi.
        card.setStrokeWidth(active ? Math.round(2 * activity.getResources().getDisplayMetrics().density) : 0);

        TextView icon = view.findViewById(R.id.ruleIcon);
        icon.setText(rule.icon);
        TextView name = view.findViewById(R.id.ruleName);
        name.setText(rule.name);
        TextView statusView = view.findViewById(R.id.ruleStatus);
        statusView.setText(status);
        statusView.setTextColor(rule.enabled ? accent : gray);
        TextView meta = view.findViewById(R.id.ruleMeta);
        String metaText = summary(rule) + " · " + activity.getString(R.string.rule_apps, rule.apps.size());
        meta.setText(metaText);

        // Butun karta bitta gap bo'lib o'qiladi.
        card.setContentDescription(activity.getString(R.string.rule_card_description,
                rule.name, activity.getString(badgeText), status, metaText));
        card.setOnClickListener(v -> edit(rule));
        ViewCompat.replaceAccessibilityAction(card, AccessibilityActionCompat.ACTION_CLICK,
                activity.getString(R.string.rule_edit), null);

        View more = view.findViewById(R.id.ruleMore);
        more.setContentDescription(activity.getString(R.string.rule_more, rule.name));
        more.setOnClickListener(v -> showMenu(more, rule));
    }

    /** "Du–Ju, 09:00–17:00" yoki "Har kuni". */
    private String summary(BlockRule rule) {
        String days = RuleText.days(activity, rule.days);
        if (rule.type == BlockRule.Type.SCHEDULE) {
            return days + ", " + RuleText.time(rule.startMinute) + "–" + RuleText.time(rule.endMinute);
        }
        return days;
    }

    /** Mavjud qoidani o'zgartirish uni zaiflashtirishi mumkin: Strict Mode'da tasdiq kerak. */
    private void edit(BlockRule rule) {
        StrictGate.run(activity, () ->
                activity.startActivity(RuleEditorActivity.createIntent(activity, rule.id)));
    }

    private void showMenu(View anchor, BlockRule rule) {
        PopupMenu menu = new PopupMenu(activity, anchor);
        menu.getMenu().add(0, 1, 0, R.string.rule_edit);
        if (rule.pausedUntil > System.currentTimeMillis()) {
            menu.getMenu().add(0, 2, 1, R.string.rule_resume);
        } else if (rule.enabled) {
            menu.getMenu().add(0, 3, 1, R.string.rule_pause_hour);
            menu.getMenu().add(0, 4, 2, R.string.rule_pause_today);
        }
        menu.getMenu().add(0, 5, 3, R.string.rule_delete);
        menu.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case 1:
                    edit(rule);
                    break;
                case 2:
                    pause(rule, 0);
                    break;
                case 3:
                    StrictGate.run(activity, () ->
                            pause(rule, System.currentTimeMillis() + TimeUnit.HOURS.toMillis(1)));
                    break;
                case 4:
                    Calendar midnight = Calendar.getInstance();
                    midnight.add(Calendar.MINUTE, (int) LimitRules.minutesUntilMidnight(midnight));
                    midnight.set(Calendar.SECOND, 0);
                    StrictGate.run(activity, () -> pause(rule, midnight.getTimeInMillis()));
                    break;
                case 5:
                    StrictGate.run(activity, () -> confirmDelete(rule));
                    break;
                default:
                    return false;
            }
            return true;
        });
        menu.show();
    }

    /** Vaqtincha o'chirib qo'yadi. {@code until} 0 bo'lsa - darhol qayta yoqadi. */
    private void pause(BlockRule rule, long until) {
        rule.pausedUntil = until;
        store.save(rule);
        refresh();
    }

    private void confirmDelete(BlockRule rule) {
        new MaterialAlertDialogBuilder(activity)
                .setMessage(activity.getString(R.string.rule_delete_confirm, rule.name))
                .setPositiveButton(R.string.rule_delete, (d, w) -> {
                    store.delete(rule.id);
                    refresh();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
