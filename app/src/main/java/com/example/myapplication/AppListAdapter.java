package com.example.myapplication;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.color.MaterialColors;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.List;
import java.util.concurrent.TimeUnit;

/** Ilovalar ro'yxatini ekrandagi qatorlarga aylantiradi. */
public class AppListAdapter extends RecyclerView.Adapter<AppListAdapter.AppViewHolder> {

    /** Qator bosilganda nima qilishni MainActivity shu orqali aytadi. */
    interface OnAppClickListener {
        void onAppClick(AppInfo app, int position);
    }

    private final List<AppInfo> apps;
    private final LimitStore limitStore;
    private final OnAppClickListener listener;
    // Ilovalarning bugungi vaqti. Ruxsat berilmagan bo'lsa null.
    private DayUsage usage;

    AppListAdapter(List<AppInfo> apps, LimitStore limitStore, OnAppClickListener listener) {
        this.apps = apps;
        this.limitStore = limitStore;
        this.listener = listener;
    }

    /** Yangi hisobni qabul qilib, ro'yxatni qayta chizadi. */
    void setUsage(DayUsage usage) {
        this.usage = usage;
        notifyItemRangeChanged(0, apps.size());
    }

    // Yangi bo'sh qator yaratadi.
    @NonNull
    @Override
    public AppViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_app, parent, false);
        return new AppViewHolder(row);
    }

    // Qatorni kerakli ilova ma'lumoti bilan to'ldiradi.
    @Override
    public void onBindViewHolder(@NonNull AppViewHolder holder, int position) {
        AppInfo app = apps.get(position);
        holder.name.setText(app.name);
        holder.icon.setImageDrawable(app.icon);

        holder.limit.setText(describe(holder.itemView.getContext(), app.packageName));
        showProgress(holder.progress, app.packageName);

        holder.itemView.setOnClickListener(v -> listener.onAppClick(app, position));
    }

    /** Limitning necha foizi ishlatilganini chiziq bilan ko'rsatadi. */
    private void showProgress(LinearProgressIndicator progress, String packageName) {
        int limit = limitStore.getLimit(packageName);
        // Limit yo'q yoki vaqtni bilmasak, ko'rsatadigan narsa yo'q.
        if (usage == null || limit == LimitStore.NO_LIMIT) {
            progress.setVisibility(View.GONE);
            return;
        }
        long usedMinutes = TimeUnit.MILLISECONDS.toMinutes(usage.getMillis(packageName));
        int percent = (int) Math.min(100, usedMinutes * 100 / limit);

        // Limit tugagan bo'lsa chiziq qizil, aks holda ko'k.
        int colorAttr = percent >= 100
                ? com.google.android.material.R.attr.colorError
                : androidx.appcompat.R.attr.colorPrimary;
        progress.setIndicatorColor(MaterialColors.getColor(progress, colorAttr));
        progress.setProgress(percent);
        progress.setVisibility(View.VISIBLE);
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

    /** Nom ostidagi matn: bugungi vaqt va limit. */
    private String describe(Context context, String packageName) {
        int limit = limitStore.getLimit(packageName);
        String limitText = limit == LimitStore.NO_LIMIT
                ? context.getString(R.string.no_limit)
                : context.getString(R.string.daily_limit, limit);
        if (limitStore.hasPending(packageName)) {
            int pending = limitStore.getPendingLimit(packageName);
            String pendingText = pending == LimitStore.NO_LIMIT
                    ? context.getString(R.string.tomorrow_no_limit)
                    : context.getString(R.string.tomorrow_minutes, pending);
            limitText = context.getString(R.string.limit_tomorrow, limitText, pendingText);
        }
        if (usage == null) {
            return limitText;
        }
        long minutes = TimeUnit.MILLISECONDS.toMinutes(usage.getMillis(packageName));
        return context.getString(R.string.used_today, minutes, limitText);
    }

    @Override
    public int getItemCount() {
        return apps.size();
    }

    /** Bitta qatordagi rasm va matnlarni eslab turadi. */
    static class AppViewHolder extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView name;
        final TextView limit;
        final LinearProgressIndicator progress;

        AppViewHolder(@NonNull View row) {
            super(row);
            icon = row.findViewById(R.id.appIcon);
            name = row.findViewById(R.id.appName);
            limit = row.findViewById(R.id.appLimit);
            progress = row.findViewById(R.id.appProgress);
        }
    }
}
