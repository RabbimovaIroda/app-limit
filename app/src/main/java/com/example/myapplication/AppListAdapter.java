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

    private final List<AppInfo> apps;

    AppListAdapter(List<AppInfo> apps) {
        this.apps = apps;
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
    }

    @Override
    public int getItemCount() {
        return apps.size();
    }

    /** Bitta qatordagi rasm va matnni eslab turadi. */
    static class AppViewHolder extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView name;

        AppViewHolder(@NonNull View row) {
            super(row);
            icon = row.findViewById(R.id.appIcon);
            name = row.findViewById(R.id.appName);
        }
    }
}
