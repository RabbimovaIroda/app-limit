package com.example.myapplication;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.List;

/** Tanlangan kunda eng ko'p ishlatilgan ilovalar ro'yxati. */
class StatsAppAdapter extends RecyclerView.Adapter<StatsAppAdapter.RowHolder> {

    /** Ro'yxatdagi bitta qator: ilova va o'sha kuni ishlatilgan daqiqalar. */
    static class Row {
        final AppInfo app;
        final long minutes;

        Row(AppInfo app, long minutes) {
            this.app = app;
            this.minutes = minutes;
        }
    }

    private final List<Row> rows = new ArrayList<>();

    // Boshqa kun tanlanganda ro'yxat butunlay almashadi, shuning uchun hammasini qayta chizamiz.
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
        holder.icon.setImageDrawable(row.app.icon);
        holder.name.setText(row.app.name);
        holder.time.setText(TimeText.format(holder.itemView.getContext(), row.minutes));
        // Chiziq birinchi (eng ko'p ishlatilgan) ilovaga nisbatan.
        long top = rows.get(0).minutes;
        holder.bar.setProgress((int) (row.minutes * 100 / Math.max(1, top)));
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
