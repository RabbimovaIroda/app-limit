package com.example.myapplication;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Bloklashni zaiflashtiradigan har bir amal shu "darvoza"dan o'tadi.
 * Strict Mode o'chiq bo'lsa, amal darhol bajariladi. Yoqilgan bo'lsa - PIN so'raladi
 * yoki 5 daqiqa kutish kerak bo'ladi.
 */
class StrictGate {

    static boolean isOn(Context context) {
        return new StrictStore(context).isEnabled();
    }

    static void run(Context context, Runnable action) {
        StrictStore store = new StrictStore(context);
        long now = System.currentTimeMillis();
        StrictPolicy.WaitState wait = store.waitState(now);
        if (!store.isEnabled() || wait == StrictPolicy.WaitState.OPEN) {
            action.run();
        } else if (store.getMethod() == StrictPolicy.Method.PIN && wait == StrictPolicy.WaitState.NONE) {
            askPin(context, store, action);
        } else {
            showWait(context, store);
        }
    }

    private static void showWait(Context context, StrictStore store) {
        long now = System.currentTimeMillis();
        if (store.waitState(now) == StrictPolicy.WaitState.PENDING) {
            long readyAt = store.getReadyAt();
            new MaterialAlertDialogBuilder(context)
                    .setTitle(R.string.strict_wait_pending_title)
                    .setMessage(context.getString(R.string.strict_wait_pending_text,
                            ShortTime.format(context, readyAt - now), RuleText.time(readyAt)))
                    .setPositiveButton(R.string.strict_ok, null)
                    .setNeutralButton(R.string.strict_wait_cancel, (d, w) -> store.cancelRequest())
                    .show();
            return;
        }
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.strict_wait_title)
                .setMessage(R.string.strict_wait_text)
                .setPositiveButton(R.string.strict_wait_request, (d, w) -> {
                    store.requestUnlock(System.currentTimeMillis(), StrictPolicy.WAIT);
                    Toast.makeText(context, R.string.strict_wait_requested, Toast.LENGTH_LONG).show();
                })
                .setNegativeButton(R.string.strict_wait_no, null)
                .show();
    }

    // Dialog ichidagi ko'rinishning "ota"si yo'q: uni AlertDialog o'zi joylaydi.
    @SuppressLint("InflateParams")
    private static void askPin(Context context, StrictStore store, Runnable action) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_pin, null);
        TextInputLayout layout = view.findViewById(R.id.pinLayout);
        TextInputEditText input = view.findViewById(R.id.pinInput);
        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.strict_pin_title)
                .setMessage(R.string.strict_pin_text)
                .setView(view)
                .setPositiveButton(R.string.strict_pin_confirm, null)
                .setNegativeButton(R.string.cancel, null)
                .setNeutralButton(R.string.strict_pin_forgot, (d, w) -> confirmForgot(context, store))
                .show();
        input.requestFocus();
        // Noto'g'ri PIN'da oyna yopilmasligi uchun tugmani o'zimiz boshqaramiz.
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(v -> {
            long now = System.currentTimeMillis();
            if (store.getLockedUntil() > now) {
                layout.setError(context.getString(R.string.strict_pin_locked,
                        ShortTime.format(context, store.getLockedUntil() - now)));
                return;
            }
            if (store.checkPin(String.valueOf(input.getText()), now)) {
                dialog.dismiss();
                action.run();
            } else {
                input.setText(null);
                layout.setError(store.getLockedUntil() > now
                        ? context.getString(R.string.strict_pin_locked,
                        ShortTime.format(context, store.getLockedUntil() - now))
                        : context.getString(R.string.strict_pin_wrong));
            }
        });
    }

    private static void confirmForgot(Context context, StrictStore store) {
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.strict_pin_forgot)
                .setMessage(R.string.strict_forgot_text)
                .setPositiveButton(R.string.strict_wait_request, (d, w) -> {
                    store.requestUnlock(System.currentTimeMillis(), StrictPolicy.FORGOT_PIN_WAIT);
                    Toast.makeText(context, R.string.strict_forgot_requested, Toast.LENGTH_LONG).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /** Yangi PIN qo'yish: ikki marta kiritiladi. */
    @SuppressLint("InflateParams")
    static void setUpPin(Context context, Runnable onDone) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_pin, null);
        TextInputLayout layout = view.findViewById(R.id.pinLayout);
        TextInputEditText input = view.findViewById(R.id.pinInput);
        TextInputLayout repeatLayout = view.findViewById(R.id.pinRepeatLayout);
        TextInputEditText repeat = view.findViewById(R.id.pinRepeatInput);
        repeatLayout.setVisibility(View.VISIBLE);
        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.strict_pin_new_title)
                .setMessage(R.string.strict_pin_new_text)
                .setView(view)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .show();
        input.requestFocus();
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(v -> {
            String pin = String.valueOf(input.getText());
            layout.setError(StrictPolicy.isValidPin(pin) ? null : context.getString(R.string.strict_pin_format));
            boolean same = pin.equals(String.valueOf(repeat.getText()));
            repeatLayout.setError(same ? null : context.getString(R.string.strict_pin_mismatch));
            if (StrictPolicy.isValidPin(pin) && same) {
                new StrictStore(context).enableWithPin(pin);
                dialog.dismiss();
                onDone.run();
            }
        });
    }
}
