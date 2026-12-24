package com.example.myapplication;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** "Taymer": necha daqiqaga bloklashni tanlatadi (15/30/60/120 yoki o'zingiz yozgan). */
class TimerSheet {

    interface OnMinutesChosen {
        void onChosen(int minutes);
    }

    private static final int[] QUICK_CHOICES = {15, 30, 60, 120};

    // Oyna ichidagi ko'rinishning "ota"si hali yo'q: uni BottomSheetDialog o'zi joylaydi.
    @SuppressLint("InflateParams")
    static void show(Context context, int appCount, OnMinutesChosen listener) {
        BottomSheetDialog sheet = new BottomSheetDialog(context);
        View view = LayoutInflater.from(context).inflate(R.layout.sheet_timer, null);
        sheet.setContentView(view);

        TextView hint = view.findViewById(R.id.timerHint);
        hint.setText(context.getString(R.string.timer_hint, appCount));

        TextInputLayout inputLayout = view.findViewById(R.id.timerInputLayout);
        TextInputEditText input = view.findViewById(R.id.timerInput);
        ChipGroup chips = view.findViewById(R.id.timerChips);
        for (int minutes : QUICK_CHOICES) {
            Chip chip = new Chip(context);
            chip.setText(context.getString(R.string.chip_minutes, minutes));
            chip.setOnClickListener(v -> {
                input.setText(String.valueOf(minutes));
                input.setSelection(input.length());
                inputLayout.setError(null);
            });
            chips.addView(chip);
        }

        view.findViewById(R.id.timerStart).setOnClickListener(v -> {
            int minutes = LimitSheet.parseMinutes(String.valueOf(input.getText()));
            if (minutes <= 0) {
                inputLayout.setError(context.getString(R.string.limit_input_error));
                return;
            }
            sheet.dismiss();
            listener.onChosen(minutes);
        });

        if (sheet.getWindow() != null) {
            sheet.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        sheet.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        sheet.getBehavior().setSkipCollapsed(true);
        sheet.show();
    }
}
