package com.example.myapplication;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.ColorUtils;

import com.google.android.material.color.MaterialColors;

/**
 * Kunlar bo'yicha ustunli diagramma. Tayyor kutubxonasiz, Canvas'ga o'zimiz chizamiz.
 * Ustun bosilsa, o'sha kun tanlanadi.
 */
public class WeekChartView extends View {

    /** Ustun bosilganda chaqiriladi. */
    interface OnDaySelectedListener {
        void onDaySelected(int index);
    }

    private long[] values = new long[0];   // Har bir ustunning qiymati (daqiqa)
    private String[] labels = new String[0];
    private int selected = -1;
    private OnDaySelectedListener listener;

    // Paint - "mo'yqalam": rang, qalinlik, shrift. Har chizishda yangisini yaratmaslik uchun bir marta.
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bar = new RectF();

    private final int selectedColor;
    private final int barColor;
    private final int labelColor;
    private final int selectedLabelColor;

    public WeekChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        selectedColor = MaterialColors.getColor(this, androidx.appcompat.R.attr.colorPrimary);
        // Tanlanmagan ustunlar - asosiy rangning shaffofroq (40%) nusxasi: fonda yaxshi ko'rinadi.
        barColor = ColorUtils.setAlphaComponent(selectedColor, 102);
        labelColor = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurfaceVariant);
        selectedLabelColor = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurface);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTextSize(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, 12, getResources().getDisplayMetrics()));
    }

    void setData(long[] values, String[] labels) {
        this.values = values;
        this.labels = labels;
        invalidate(); // "Qayta chiz" degani: Android keyin onDraw'ni chaqiradi.
    }

    void setSelected(int index) {
        selected = index;
        invalidate();
    }

    void setOnDaySelectedListener(OnDaySelectedListener listener) {
        this.listener = listener;
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        int count = values.length;
        if (count == 0) {
            return;
        }
        float slot = (float) getWidth() / count;  // Bitta kunga tegishli kenglik
        float labelArea = dp(28);                 // Pastda kun nomlari uchun joy
        float chartBottom = getHeight() - labelArea;
        float chartHeight = chartBottom - dp(8);
        float barWidth = Math.min(slot * 0.55f, dp(36));
        float radius = dp(8);

        long max = 1;
        for (long value : values) {
            max = Math.max(max, value);
        }

        for (int i = 0; i < count; i++) {
            float centerX = slot * i + slot / 2;
            // Eng katta qiymat to'liq balandlikni oladi, qolganlari unga nisbatan.
            // 0 bo'lsa ham kichik "tag" chizamiz, kun bo'sh ekani ko'rinsin.
            float height = Math.max(dp(4), chartHeight * values[i] / max);
            bar.set(centerX - barWidth / 2, chartBottom - height, centerX + barWidth / 2, chartBottom);
            barPaint.setColor(i == selected ? selectedColor : barColor);
            canvas.drawRoundRect(bar, radius, radius, barPaint);

            boolean isSelected = i == selected;
            labelPaint.setColor(isSelected ? selectedLabelColor : labelColor);
            labelPaint.setTypeface(isSelected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            canvas.drawText(labels[i], centerX, getHeight() - dp(8), labelPaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (values.length == 0) {
            return false;
        }
        if (event.getAction() == MotionEvent.ACTION_UP) {
            // Barmoq qaysi kunning ustiga tushganini kenglikdan hisoblaymiz.
            int index = (int) (event.getX() / getWidth() * values.length);
            index = Math.max(0, Math.min(values.length - 1, index));
            setSelected(index);
            if (listener != null) {
                listener.onDaySelected(index);
            }
            performClick();
        }
        return true; // Barmoq harakatini biz qabul qildik.
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}
