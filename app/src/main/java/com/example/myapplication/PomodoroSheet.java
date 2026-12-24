package com.example.myapplication;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

/** "Pomodoro" oynasi: fokus va tanaffus uzunligi hamda tsikllar soni. */
class PomodoroSheet {

    interface OnStart {
        void onStart(int focusMinutes, int breakMinutes, int cycles);
    }

    private static final int[] FOCUS_CHOICES = {15, 25, 45, 50};
    private static final int[] BREAK_CHOICES = {5, 10, 15};
    static final int MIN_CYCLES = 1;
    static final int MAX_CYCLES = 8;

    /** Jami davomiylik daqiqada (oxirgi tanaffus yo'q). */
    static int totalMinutes(int focus, int rest, int cycles) {
        return focus * cycles + rest * (cycles - 1);
    }

    // Oyna ichidagi ko'rinishning "ota"si hali yo'q: uni BottomSheetDialog o'zi joylaydi.
    @SuppressLint("InflateParams")
    static void show(BlockStore store, Context context, int appCount, OnStart listener) {
        BottomSheetDialog sheet = new BottomSheetDialog(context);
        View view = LayoutInflater.from(context).inflate(R.layout.sheet_pomodoro, null);
        sheet.setContentView(view);

        TextView hint = view.findViewById(R.id.pomoHint);
        hint.setText(context.getString(R.string.pomo_hint, appCount));

        int[] state = {store.getDefaultFocus(), store.getDefaultBreak(), store.getDefaultCycles()};
        TextView cycles = view.findViewById(R.id.pomoCycles);
        TextView total = view.findViewById(R.id.pomoTotal);
        View minus = view.findViewById(R.id.pomoMinus);
        View plus = view.findViewById(R.id.pomoPlus);
        Runnable show = () -> {
            cycles.setText(context.getString(R.string.pomo_cycles_value, state[2]));
            minus.setEnabled(state[2] > MIN_CYCLES);
            plus.setEnabled(state[2] < MAX_CYCLES);
            int minutes = totalMinutes(state[0], state[1], state[2]);
            total.setText(context.getString(R.string.pomo_total, TimeText.format(context, minutes),
                    RuleText.time(System.currentTimeMillis() + minutes * 60_000L)));
        };
        addChips(context, view.findViewById(R.id.pomoFocus), FOCUS_CHOICES, state[0], m -> {
            state[0] = m;
            show.run();
        });
        addChips(context, view.findViewById(R.id.pomoBreak), BREAK_CHOICES, state[1], m -> {
            state[1] = m;
            show.run();
        });
        minus.setOnClickListener(v -> {
            state[2] = Math.max(MIN_CYCLES, state[2] - 1);
            show.run();
        });
        plus.setOnClickListener(v -> {
            state[2] = Math.min(MAX_CYCLES, state[2] + 1);
            show.run();
        });
        show.run();

        view.findViewById(R.id.pomoStart).setOnClickListener(v -> {
            sheet.dismiss();
            listener.onStart(state[0], state[1], state[2]);
        });
        sheet.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        sheet.getBehavior().setSkipCollapsed(true);
        sheet.show();
    }

    private interface OnMinutes {
        void on(int minutes);
    }

    private static void addChips(Context context, ChipGroup group, int[] choices,
                                 int selected, OnMinutes listener) {
        boolean found = false;
        for (int minutes : choices) {
            found |= minutes == selected;
        }
        for (int minutes : choices) {
            Chip chip = (Chip) LayoutInflater.from(context).inflate(R.layout.chip_choice, group, false);
            chip.setId(View.generateViewId());
            chip.setText(context.getString(R.string.chip_minutes, minutes));
            chip.setCheckable(true);
            // Avval saqlangan qiymat ro'yxatda bo'lmasa, birinchisi tanlanadi.
            chip.setChecked(found ? minutes == selected : minutes == choices[0]);
            chip.setOnCheckedChangeListener((button, checked) -> {
                if (checked) {
                    listener.on(minutes);
                }
            });
            group.addView(chip);
        }
        if (!found) {
            listener.on(choices[0]);
        }
    }
}
