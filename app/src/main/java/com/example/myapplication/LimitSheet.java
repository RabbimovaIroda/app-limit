package com.example.myapplication;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Pastdan chiqadigan limit oynasi. Bosh ekran ham, tafsilot sahifasi ham shuni ochadi. */
class LimitSheet {

    private static final int[] QUICK_CHOICES = {30, 60, 120};
    private static final int MAX_MINUTES = 24 * 60;

    // Oyna ichidagi ko'rinishning "ota"si hali yo'q: uni BottomSheetDialog o'zi joylaydi.
    @SuppressLint("InflateParams")
    static void show(Context context, String packageName, String appName,
                     LimitStore store, Runnable onSaved) {
        BottomSheetDialog sheet = new BottomSheetDialog(context);
        View view = LayoutInflater.from(context).inflate(R.layout.sheet_limit, null);
        sheet.setContentView(view);

        int current = store.getLimit(packageName);
        TextView title = view.findViewById(R.id.sheetTitle);
        title.setText(context.getString(R.string.limit_sheet_title, appName));
        TextView currentText = view.findViewById(R.id.sheetCurrent);
        String now = current == LimitStore.NO_LIMIT
                ? context.getString(R.string.limit_current_none)
                : context.getString(R.string.limit_current, current);
        if (store.hasPending(packageName)) {
            int pending = store.getPendingLimit(packageName);
            now += context.getString(R.string.limit_pending_note, pending == LimitStore.NO_LIMIT
                    ? context.getString(R.string.tomorrow_no_limit)
                    : context.getString(R.string.tomorrow_minutes, pending));
        }
        currentText.setText(now);

        TextInputLayout inputLayout = view.findViewById(R.id.sheetInputLayout);
        TextInputEditText input = view.findViewById(R.id.sheetInput);
        if (current != LimitStore.NO_LIMIT) {
            input.setText(String.valueOf(current));
        }

        // Tayyor variantlar: bosilsa, raqam maydonga yoziladi.
        ChipGroup chips = view.findViewById(R.id.sheetChips);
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

        view.findViewById(R.id.sheetSave).setOnClickListener(v -> {
            int minutes = parseMinutes(String.valueOf(input.getText()));
            if (minutes <= 0) {
                inputLayout.setError(context.getString(R.string.limit_input_error));
                return;
            }
            saveGuarded(context, store, packageName, minutes, sheet, onSaved);
        });

        View remove = view.findViewById(R.id.sheetRemove);
        remove.setVisibility(current == LimitStore.NO_LIMIT ? View.GONE : View.VISIBLE);
        remove.setOnClickListener(v -> {
            saveGuarded(context, store, packageName, LimitStore.NO_LIMIT, sheet, onSaved);
        });

        // Klaviatura ochilganda oyna yuqoriga suriladi, to'liq ochiq holda ko'rsatiladi.
        if (sheet.getWindow() != null) {
            sheet.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        sheet.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        sheet.getBehavior().setSkipCollapsed(true);
        sheet.show();
    }

    /** Matnni daqiqaga aylantiradi. Noto'g'ri bo'lsa (bo'sh, 0, 1440 dan katta) -1. */
    static int parseMinutes(String text) {
        try {
            int minutes = Integer.parseInt(text.trim());
            return minutes >= 1 && minutes <= MAX_MINUTES ? minutes : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** Limitni yumshatish (oshirish yoki olib tashlash) Strict Mode'da tasdiq talab qiladi. */
    private static void saveGuarded(Context context, LimitStore store, String packageName, int minutes,
                                    BottomSheetDialog sheet, Runnable onSaved) {
        Runnable save = () -> {
            save(context, store, packageName, minutes);
            sheet.dismiss();
            onSaved.run();
        };
        if (LimitRules.appliesNow(store.getLimit(packageName), minutes)) {
            save.run(); // Qattiqroq limit: tasdiq shart emas.
        } else {
            StrictGate.run(context, save);
        }
    }

    private static void save(Context context, LimitStore store, String packageName, int minutes) {
        boolean appliedNow = store.requestLimit(packageName, minutes);
        if (!appliedNow) {
            Toast.makeText(context, R.string.limit_saved_tomorrow, Toast.LENGTH_LONG).show();
        }
    }
}
