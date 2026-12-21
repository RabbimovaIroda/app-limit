package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/** Ilovalar ro'yxatini ekrandagi qatorlarga aylantiradi. */
public class AppListAdapter extends RecyclerView.Adapter<AppListAdapter.AppViewHolder> {

    /** Qator bosilganda nima qilishni MainActivity shu orqali aytadi. */
    interface OnAppClickListener {
        void onAppClick(AppInfo app, int position);
    }

    private final List<AppInfo> apps;
    private final LimitStore limitStore;
    private final OnAppClickListener listener;

    AppListAdapter(List<AppInfo> apps, LimitStore limitStore, OnAppClickListener listener) {
        this.apps = apps;
        this.limitStore = limitStore;
        this.listener = listener;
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

        int limit = limitStore.getLimit(app.packageName);
        if (limit == LimitStore.NO_LIMIT) {
            holder.limit.setText(R.string.no_limit);
        } else {
            holder.limit.setText(
                    holder.itemView.getContext().getString(R.string.daily_limit, limit));
        }

        holder.itemView.setOnClickListener(v -> listener.onAppClick(app, position));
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

        AppViewHolder(@NonNull View row) {
            super(row);
            icon = row.findViewById(R.id.appIcon);
            name = row.findViewById(R.id.appName);
            limit = row.findViewById(R.id.appLimit);
        }
    }
}
