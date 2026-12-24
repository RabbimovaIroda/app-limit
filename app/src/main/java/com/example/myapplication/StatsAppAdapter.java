package com.example.myapplication;

import android.annotation.SuppressLint;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.List;

/** Statistika ro'yxati: ilovalar yoki kategoriyalar, ko'pdan kamga. */
class StatsAppAdapter extends RecyclerView.Adapter<StatsAppAdapter.RowHolder> {

    /** Bitta qator: ikonka (yoki rangli doiracha), nom, daqiqalar va chiziq rangi. */
    static class Row {
        final Drawable icon;
        final boolean smallIcon; // Kategoriya doirachasi ikonka kattaligiga cho'zilmasin
        final String name;
        final long minutes;
        @ColorInt
        final int color;

        Row(Drawable icon, boolean smallIcon, String name, long minutes, @ColorInt int color) {
            this.icon = icon;
            this.smallIcon = smallIcon;
            this.name = name;
            this.minutes = minutes;
            this.color = color;
        }
    }

    private final List<Row> rows = new ArrayList<>();

    // Rejim yoki tab almashganda ro'yxat butunlay almashadi, shuning uchun hammasini qayta chizamiz.
    @SuppressLint("NotifyDataSetChanged")
    void setRows(List<Row> newRows) {
        rows.clear();
        rows.addAll(newRows);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RowHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_stat_app, parent, false);
        return new RowHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RowHolder holder, int position) {
        Row row = rows.get(position);
        String time = TimeText.format(holder.itemView.getContext(), row.minutes);
        holder.icon.setScaleType(row.smallIcon ? ImageView.ScaleType.CENTER : ImageView.ScaleType.FIT_CENTER);
        holder.icon.setImageDrawable(row.icon);
        holder.name.setText(row.name);
        holder.time.setText(time);
        // Chiziq birinchi (eng ko'p ishlatilgan) qatorga nisbatan.
        long top = rows.get(0).minutes;
        holder.bar.setIndicatorColor(row.color);
        holder.bar.setProgress((int) (row.minutes * 100 / Math.max(1, top)));
        holder.itemView.setContentDescription(holder.itemView.getContext()
                .getString(R.string.stat_row_description, row.name, time));
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static class RowHolder extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView name;
        final TextView time;
        final LinearProgressIndicator bar;

        RowHolder(@NonNull View view) {
            super(view);
            icon = view.findViewById(R.id.statIcon);
            name = view.findViewById(R.id.statName);
            time = view.findViewById(R.id.statTime);
            bar = view.findViewById(R.id.statBar);
        }
    }
}
