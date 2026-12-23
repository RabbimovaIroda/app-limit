package com.example.myapplication;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.List;
import java.util.concurrent.TimeUnit;

/** Ilovalar ro'yxatini ekrandagi qatorlarga aylantiradi. */
public class AppListAdapter extends RecyclerView.Adapter<AppListAdapter.AppViewHolder> {

    /** Qator yoki "+ Limit" bosilganda nima qilishni MainActivity shu orqali aytadi. */
    interface Listener {
        void onAppClick(AppInfo app);

        void onAddLimit(AppInfo app, int position);
    }

    private final List<AppInfo> apps;
    private final LimitStore limitStore;
    private final Listener listener;
    // Ilovalarning bugungi vaqti. Ruxsat berilmagan bo'lsa null.
    private DayUsage usage;

    AppListAdapter(List<AppInfo> apps, LimitStore limitStore, Listener listener) {
        this.apps = apps;
        this.limitStore = limitStore;
        this.listener = listener;
    }

    /** Yangi hisobni qabul qilib, ro'yxatni qayta chizadi. */
    void setUsage(DayUsage usage) {
        this.usage = usage;
        notifyItemRangeChanged(0, apps.size());
    }

    @NonNull
    @Override
    public AppViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_app, parent, false);
        return new AppViewHolder(row);
    }

    @Override
    public void onBindViewHolder(@NonNull AppViewHolder holder, int position) {
        Context context = holder.itemView.getContext();
        AppInfo app = apps.get(position);
        int limit = limitStore.getLimit(app.packageName);
        long minutes = usage == null ? 0
                : TimeUnit.MILLISECONDS.toMinutes(usage.getMillis(app.packageName));
        boolean hasLimit = limit != LimitStore.NO_LIMIT;

        holder.icon.setImageDrawable(app.icon);
        holder.name.setText(app.name);
        String limitText = limitText(context, app.packageName, limit);
        holder.limit.setText(usage == null ? limitText
                : context.getString(R.string.used_today, minutes, limitText));

        // Limit bo'lsa: chiziq va foiz. Bo'lmasa: "+ Limit" tugmasi.
        int percent = UsageProgress.percent(minutes, limit);
        if (hasLimit && usage != null) {
            UsageProgress.Level level = UsageProgress.level(percent);
            holder.progress.setIndicatorColor(StatusColors.bar(context, level));
            holder.progress.setProgress(Math.min(100, percent));
            holder.percent.setText(context.getString(R.string.percent, percent));
            holder.percent.setTextColor(StatusColors.text(context, level));
            holder.progressRow.setVisibility(View.VISIBLE);
        } else {
            holder.progressRow.setVisibility(View.GONE);
        }
        holder.addLimit.setVisibility(hasLimit ? View.GONE : View.VISIBLE);
        holder.addLimit.setContentDescription(context.getString(R.string.add_limit_for, app.name));
        // Ichki tugmaning o'z click'i bor: u bosilganda qatorning click'i ishlamaydi.
        holder.addLimit.setOnClickListener(v ->
                listener.onAddLimit(app, holder.getBindingAdapterPosition()));

        // Ekran o'quvchi (TalkBack) butun qatorni bitta gap qilib o'qiydi.
        holder.itemView.setContentDescription(describe(context, app, minutes, limit, percent));
        ViewCompat.replaceAccessibilityAction(holder.itemView, AccessibilityActionCompat.ACTION_CLICK,
                context.getString(R.string.open_details_action), null);
        holder.itemView.setOnClickListener(v -> listener.onAppClick(app));
    }

    /** "Kunlik limit: 30 daqiqa", ertangi o'zgarish bilan birga. */
    private String limitText(Context context, String packageName, int limit) {
        String text = limit == LimitStore.NO_LIMIT
                ? context.getString(R.string.no_limit)
                : context.getString(R.string.daily_limit, limit);
        String pending = pendingText(context, packageName);
        return pending == null ? text : context.getString(R.string.limit_tomorrow, text, pending);
    }

    private String pendingText(Context context, String packageName) {
        if (!limitStore.hasPending(packageName)) {
            return null;
        }
        int pending = limitStore.getPendingLimit(packageName);
        return pending == LimitStore.NO_LIMIT
                ? context.getString(R.string.tomorrow_no_limit)
                : context.getString(R.string.tomorrow_minutes, pending);
    }

    /** Masalan: "Camera, bugun 9 daqiqa, kunlik limit 30 daqiqa, 30 foiz ishlatilgan". */
    private String describe(Context context, AppInfo app, long minutes, int limit, int percent) {
        String text = limit == LimitStore.NO_LIMIT
                ? context.getString(R.string.row_description_no_limit, app.name, minutes)
                : context.getString(R.string.row_description_limit, app.name, minutes, limit, percent);
        String pending = pendingText(context, app.packageName);
        return pending == null ? text : text + context.getString(R.string.row_description_pending, pending);
    }

    /** Ro'yxatdagi ilovalarning bugungi umumiy vaqti, millisekundda. */
    long getTotalMillis() {
        if (usage == null) {
            return 0;
        }
        long total = 0;
        for (AppInfo app : apps) {
            total += usage.getMillis(app.packageName);
        }
        return total;
    }

    @Override
    public int getItemCount() {
        return apps.size();
    }

    /** Bitta qatordagi ko'rinishlarni eslab turadi. */
    static class AppViewHolder extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView name;
        final TextView limit;
        final View progressRow;
        final LinearProgressIndicator progress;
        final TextView percent;
        final View addLimit;

        AppViewHolder(@NonNull View row) {
            super(row);
            icon = row.findViewById(R.id.appIcon);
            name = row.findViewById(R.id.appName);
            limit = row.findViewById(R.id.appLimit);
            progressRow = row.findViewById(R.id.progressRow);
            progress = row.findViewById(R.id.appProgress);
            percent = row.findViewById(R.id.appPercent);
            addLimit = row.findViewById(R.id.addLimitButton);
        }
    }
}
