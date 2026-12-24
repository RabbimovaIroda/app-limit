package com.example.myapplication;

import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButtonToggleGroup;

import java.util.concurrent.TimeUnit;

/** "Strict Mode" tabi. Qoidalarning o'zi {@link StrictPolicy}da, oynalar {@link StrictGate}da. */
class StrictPanel {

    private static final long TICK = TimeUnit.SECONDS.toMillis(15);

    private final AppCompatActivity activity;
    private final View root;
    private final StrictStore store;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = this::refreshAndTick;
    private final Runnable onChanged;

    /** {@code onChanged} - holat o'zgarganda (masalan, bosh ekrandagi qulf belgisi uchun). */
    StrictPanel(AppCompatActivity activity, View root, Runnable onChanged) {
        this.activity = activity;
        this.root = root;
        this.store = new StrictStore(activity);
        this.onChanged = onChanged;

        MaterialButtonToggleGroup method = root.findViewById(R.id.strictMethod);
        method.addOnButtonCheckedListener((group, id, checked) -> {
            if (checked) {
                showMethodText(id == R.id.strictMethodPin);
            }
        });
        root.findViewById(R.id.strictToggle).setOnClickListener(v -> {
            if (store.isEnabled()) {
                StrictGate.run(activity, () -> {
                    store.disable();
                    changed(R.string.strict_disabled);
                });
            } else if (method.getCheckedButtonId() == R.id.strictMethodPin) {
                StrictGate.setUpPin(activity, () -> changed(R.string.strict_enabled));
            } else {
                store.enableWithWait();
                changed(R.string.strict_enabled);
            }
        });
    }

    private void changed(int message) {
        Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
        refresh();
        onChanged.run();
    }

    void onResume() {
        refreshAndTick();
    }

    void onPause() {
        handler.removeCallbacks(tick);
    }

    private void refreshAndTick() {
        refresh();
        handler.removeCallbacks(tick);
        handler.postDelayed(tick, TICK);
    }

    private void showMethodText(boolean pin) {
        TextView text = root.findViewById(R.id.strictMethodText);
        text.setText(pin ? R.string.strict_method_pin_text : R.string.strict_method_wait_text);
    }

    void refresh() {
        boolean on = store.isEnabled();
        boolean pin = store.getMethod() == StrictPolicy.Method.PIN;
        TextView status = root.findViewById(R.id.strictStatus);
        status.setText(on ? R.string.strict_on : R.string.strict_off);
        TextView statusText = root.findViewById(R.id.strictStatusText);
        statusText.setText(on ? (pin ? R.string.strict_on_pin : R.string.strict_on_wait)
                : R.string.strict_off_text);

        // Usulni faqat Strict Mode o'chiq paytda tanlash mumkin.
        MaterialButtonToggleGroup method = root.findViewById(R.id.strictMethod);
        if (on) {
            method.check(pin ? R.id.strictMethodPin : R.id.strictMethodWait);
        }
        method.setEnabled(!on);
        for (int i = 0; i < method.getChildCount(); i++) {
            method.getChildAt(i).setEnabled(!on);
        }
        showMethodText(method.getCheckedButtonId() == R.id.strictMethodPin);

        long now = System.currentTimeMillis();
        TextView wait = root.findViewById(R.id.strictWaitStatus);
        StrictPolicy.WaitState state = on ? store.waitState(now) : StrictPolicy.WaitState.NONE;
        if (state == StrictPolicy.WaitState.PENDING) {
            wait.setText(activity.getString(R.string.strict_wait_status_pending,
                    ShortTime.format(activity, store.getReadyAt() - now)));
        } else if (state == StrictPolicy.WaitState.OPEN) {
            wait.setText(activity.getString(R.string.strict_wait_status_open, ShortTime.format(activity,
                    store.getReadyAt() + StrictPolicy.OPEN_WINDOW - now)));
        }
        wait.setVisibility(state == StrictPolicy.WaitState.NONE ? View.GONE : View.VISIBLE);

        Button toggle = root.findViewById(R.id.strictToggle);
        toggle.setText(on ? R.string.strict_disable : R.string.strict_enable);
    }
}
