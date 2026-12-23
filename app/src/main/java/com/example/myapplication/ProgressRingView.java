package com.example.myapplication;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.color.MaterialColors;

/**
 * Doira shaklidagi progress: kulrang to'liq halqa ustiga rangli yoy chiziladi.
 * O'zgarish animatsiya bilan ko'rsatiladi. Telefonda "Animatsiyalarni o'chirish"
 * yoqilgan bo'lsa, Android animatsiya vaqtini 0 qiladi va doira darhol to'ladi.
 */
public class ProgressRingView extends View {

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();

    private float shown;            // Hozir chizilgan ulush: 0..1
    private ValueAnimator animator;

    public ProgressRingView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        float stroke = 9 * getResources().getDisplayMetrics().density;
        for (Paint paint : new Paint[]{trackPaint, progressPaint}) {
            paint.setStyle(Paint.Style.STROKE); // Ichi bo'sh, faqat chiziq
            paint.setStrokeWidth(stroke);
            paint.setStrokeCap(Paint.Cap.ROUND); // Yoy uchlari yumaloq
        }
        trackPaint.setColor(MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorSurfaceVariant));
    }

    /** {@code fraction}: 0 - bo'sh, 1 - to'liq doira. */
    void setProgress(float fraction, @ColorInt int color) {
        progressPaint.setColor(color);
        float target = Math.max(0, Math.min(1, fraction));
        if (animator != null) {
            animator.cancel();
        }
        animator = ValueAnimator.ofFloat(shown, target);
        animator.setDuration(600);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(a -> {
            shown = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        float half = trackPaint.getStrokeWidth() / 2;
        // Chiziq qalinligining yarmicha ichkariga: yoy chetidan chiqib ketmasin.
        oval.set(half, half, getWidth() - half, getHeight() - half);
        canvas.drawArc(oval, 0, 360, false, trackPaint);
        if (shown > 0) {
            // -90 daraja = soat 12. Yoy soat mili yo'nalishida o'sadi.
            canvas.drawArc(oval, -90, 360 * shown, false, progressPaint);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) {
            animator.cancel();
        }
        super.onDetachedFromWindow();
    }
}
