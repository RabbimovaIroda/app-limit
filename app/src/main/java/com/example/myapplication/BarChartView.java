package com.example.myapplication;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.color.MaterialColors;

/**
 * Ustunli diagramma. Har bir ustun bir nechta rangli bo'lakdan iborat bo'lishi mumkin
 * (ustma-ust: masalan, ijtimoiy tarmoqlar + utilitalar). Qiymatlar daqiqada.
 * Hafta, mini (7 kun) va 24 soatlik diagrammalar shu bitta klassdan foydalanadi.
 */
public class BarChartView extends View {

    /** Ustun bosilganda chaqiriladi. */
    interface OnBarClickListener {
        void onBarClick(int index);
    }

    // Shkala uchun "chiroyli" maksimumlar, daqiqada: yarmi ham butun son chiqadi.
    private static final int[] NICE_MAX = {10, 20, 30, 60, 120, 180, 240, 360, 480, 600, 720, 960, 1200, 1440};

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint averagePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint averageTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path barPath = new Path();
    private final Path averagePath = new Path();

    private final int labelColor;
    private final int boldLabelColor;
    private final float density;

    private float[][] values = new float[0][];
    private int[][] colors = new int[0][];
    private String[] labels;
    private int boldLabel = -1;
    private float average = -1;
    private boolean showAxis = true;
    private OnBarClickListener listener;

    public BarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        labelColor = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurfaceVariant);
        boldLabelColor = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurface);

        gridPaint.setColor(MaterialColors.getColor(this, com.google.android.material.R.attr.colorSurfaceVariant));
        gridPaint.setStrokeWidth(dp(1));
        labelPaint.setTextSize(dp(11));
        labelPaint.setTextAlign(Paint.Align.CENTER);
        axisPaint.setTextSize(dp(10));
        axisPaint.setColor(labelColor);

        // O'rtacha chiziq: yashil punktir.
        averagePaint.setStyle(Paint.Style.STROKE);
        averagePaint.setStrokeWidth(dp(1.5f));
        averagePaint.setColor(ContextCompat.getColor(context, R.color.status_green));
        averagePaint.setPathEffect(new DashPathEffect(new float[]{dp(4), dp(3)}, 0));
        averageTextPaint.setTextSize(dp(10));
        averageTextPaint.setColor(ContextCompat.getColor(context, R.color.status_green_text));
    }

    private float dp(float value) {
        return value * density;
    }

    /**
     * @param values    har bir ustunning bo'laklari (pastdan yuqoriga), daqiqada
     * @param colors    har bir bo'lakning rangi, {@code values} bilan bir xil shaklda
     * @param labels    ustun ostidagi yozuvlar; null bo'lgan joyga yozilmaydi
     * @param boldLabel qaysi ustun yozuvi qalin bo'lsin (-1: hech qaysi)
     */
    void setData(float[][] values, int[][] colors, @Nullable String[] labels, int boldLabel) {
        this.values = values;
        this.colors = colors;
        this.labels = labels;
        this.boldLabel = boldLabel;
        invalidate();
    }

    /** O'rtacha chiziq qayerdan o'tsin (daqiqada). Manfiy bo'lsa, chizilmaydi. */
    void setAverage(float minutes) {
        average = minutes;
        invalidate();
    }

    /** O'ngdagi shkala yozuvlari va chiziqlari (mini diagrammada kerak emas). */
    void setShowAxis(boolean show) {
        showAxis = show;
        invalidate();
    }

    void setOnBarClickListener(OnBarClickListener listener) {
        this.listener = listener;
    }

    private static float sum(float[] parts) {
        float total = 0;
        for (float part : parts) {
            total += part;
        }
        return total;
    }

    /** Eng uzun ustundan katta bo'lgan eng kichik "chiroyli" son. */
    static int niceMax(float value) {
        for (int nice : NICE_MAX) {
            if (value <= nice) {
                return nice;
            }
        }
        return (int) Math.ceil(value / 240) * 240;
    }

    private String axisText(int minutes) {
        return minutes < 60
                ? getContext().getString(R.string.axis_minutes, minutes)
                : getContext().getString(R.string.axis_hours, minutes / 60);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        int count = values.length;
        if (count == 0) {
            return;
        }
        float labelHeight = labels != null ? dp(20) : 0;
        float axisWidth = showAxis ? dp(48) : 0;
        float left = getPaddingLeft();
        float right = getWidth() - getPaddingRight() - axisWidth;
        float top = dp(8);
        float bottom = getHeight() - labelHeight;
        float height = bottom - top;

        float highest = Math.max(average, 0);
        for (float[] bar : values) {
            highest = Math.max(highest, sum(bar));
        }
        int max = niceMax(highest);

        float averageY = average > 0 ? bottom - height * average / max : Float.NaN;

        // Gorizontal chiziqlar: pastda, o'rtada va tepada.
        if (showAxis) {
            for (int step = 0; step <= 2; step++) {
                float y = bottom - height * step / 2;
                canvas.drawLine(left, y, right, y, gridPaint);
                // "o'rtacha" yozuvi bilan ustma-ust tushsa, shkala yozuvini chizmaymiz.
                boolean nearAverage = Math.abs(y - averageY) < dp(12);
                if (step > 0 && !nearAverage) {
                    canvas.drawText(axisText(max * step / 2), right + dp(6), y + dp(3.5f), axisPaint);
                }
            }
        }

        float slot = (right - left) / count;
        float barWidth = Math.min(slot * 0.62f, dp(28));
        float radius = Math.min(barWidth / 2, dp(5));
        for (int i = 0; i < count; i++) {
            float center = left + slot * (i + 0.5f);
            float x0 = center - barWidth / 2;
            float x1 = center + barWidth / 2;
            float total = sum(values[i]);
            if (total > 0) {
                float barTop = bottom - Math.max(height * total / max, dp(2));
                // Ustun shaklini yumaloq to'rtburchak qilib "kesamiz", ichiga bo'laklarni chizamiz.
                barPath.reset();
                barPath.addRoundRect(x0, barTop, x1, bottom, radius, radius, Path.Direction.CW);
                canvas.save();
                canvas.clipPath(barPath);
                float y = bottom;
                for (int part = 0; part < values[i].length; part++) {
                    float partHeight = (bottom - barTop) * values[i][part] / total;
                    barPaint.setColor(colors[i][part]);
                    canvas.drawRect(x0, y - partHeight, x1, y, barPaint);
                    y -= partHeight;
                }
                canvas.restore();
            } else if (count <= 7) {
                // Bo'sh kun ham ko'rinsin: ingichka chiziq.
                canvas.drawRoundRect(x0, bottom - dp(3), x1, bottom, dp(1.5f), dp(1.5f), gridPaint);
            }

            if (labels != null && labels[i] != null) {
                boolean bold = i == boldLabel;
                labelPaint.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                labelPaint.setColor(bold ? boldLabelColor : labelColor);
                // Chekkadagi yozuv diagrammadan chiqib ketmasin.
                float half = labelPaint.measureText(labels[i]) / 2;
                float x = Math.max(left + half, Math.min(right - half, center));
                canvas.drawText(labels[i], x, getHeight() - dp(4), labelPaint);
            }
        }

        if (average > 0) {
            float y = averageY;
            averagePath.reset();
            averagePath.moveTo(left, y);
            averagePath.lineTo(right, y);
            canvas.drawPath(averagePath, averagePaint);
            canvas.drawText(getContext().getString(R.string.chart_average), right + dp(6),
                    y + dp(3.5f), averageTextPaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (listener == null || values.length == 0) {
            return super.onTouchEvent(event);
        }
        if (event.getAction() == MotionEvent.ACTION_UP) {
            float axisWidth = showAxis ? dp(48) : 0;
            float width = getWidth() - getPaddingLeft() - getPaddingRight() - axisWidth;
            int index = (int) ((event.getX() - getPaddingLeft()) / (width / values.length));
            index = Math.max(0, Math.min(values.length - 1, index));
            performClick();
            listener.onBarClick(index);
        }
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}
