package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Jadval yoki ochish limitini yaratish va tahrirlash. */
public class RuleEditorActivity extends AppCompatActivity {

    private static final String EXTRA_RULE = "rule";
    private static final String[] ICONS = {"🎯", "💼", "📚", "🌙", "📱", "🎮", "🍽️", "🏃", "🚧"};

    private RuleStore store;
    private BlockRule rule;
    private boolean isNew;

    private final ActivityResultLauncher<Intent> pickApps = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    rule.apps.clear();
                    rule.apps.addAll(AppPickerActivity.readResult(result.getData()));
                    showApps();
                }
            });

    /** {@code ruleId} null bo'lsa - yangi qoida. */
    static Intent createIntent(Context context, String ruleId) {
        return new Intent(context, RuleEditorActivity.class).putExtra(EXTRA_RULE, ruleId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_rule_editor);
        SystemBars.updateIcons(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.editorRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        store = new RuleStore(this);
        String id = getIntent().getStringExtra(EXTRA_RULE);
        rule = id == null ? null : store.get(id);
        isNew = rule == null;
        if (isNew) {
            rule = new BlockRule();
            rule.icon = ICONS[0];
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(isNew ? R.string.rule_new_title : R.string.rule_edit_title);
        toolbar.setNavigationOnClickListener(v -> finish());

        setUpType();
        setUpName();
        setUpIcons();
        setUpTimes();
        setUpDays();
        showApps();
        findViewById(R.id.ruleAppsButton).setOnClickListener(v ->
                pickApps.launch(AppPickerActivity.createIntent(this, rule.apps)));

        TextInputEditText opens = findViewById(R.id.ruleOpens);
        opens.setText(String.valueOf(rule.maxOpens));
        MaterialSwitch enabled = findViewById(R.id.ruleEnabled);
        enabled.setChecked(rule.enabled);

        Button delete = findViewById(R.id.ruleDelete);
        delete.setVisibility(isNew ? View.GONE : View.VISIBLE);
        delete.setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                .setMessage(getString(R.string.rule_delete_confirm, rule.name))
                .setPositiveButton(R.string.rule_delete, (d, w) -> {
                    store.delete(rule.id);
                    finish();
                })
                .setNegativeButton(R.string.cancel, null)
                .show());
        findViewById(R.id.ruleSave).setOnClickListener(v -> save());
    }

    private void setUpType() {
        MaterialButtonToggleGroup type = findViewById(R.id.ruleType);
        type.check(rule.type == BlockRule.Type.SCHEDULE ? R.id.ruleTypeSchedule : R.id.ruleTypeOpens);
        type.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                rule.type = checkedId == R.id.ruleTypeSchedule
                        ? BlockRule.Type.SCHEDULE : BlockRule.Type.OPEN_LIMIT;
                showType();
            }
        });
        showType();
    }

    private void showType() {
        boolean schedule = rule.type == BlockRule.Type.SCHEDULE;
        findViewById(R.id.scheduleSection).setVisibility(schedule ? View.VISIBLE : View.GONE);
        findViewById(R.id.opensSection).setVisibility(schedule ? View.GONE : View.VISIBLE);
    }

    private void setUpName() {
        TextInputEditText name = findViewById(R.id.ruleName);
        name.setText(rule.name);
        TextInputLayout layout = findViewById(R.id.ruleNameLayout);
        // Yozishni boshlashi bilan xato yo'qoladi.
        name.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                layout.setError(null);
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });
    }

    private void setUpIcons() {
        ChipGroup icons = findViewById(R.id.ruleIcons);
        for (String icon : ICONS) {
            Chip chip = (Chip) getLayoutInflater().inflate(R.layout.chip_choice, icons, false);
            chip.setText(icon);
            chip.setTextSize(20);
            chip.setCheckable(true);
            chip.setContentDescription(getString(R.string.rule_icon_choice, icon));
            chip.setChecked(icon.equals(rule.icon));
            chip.setOnCheckedChangeListener((button, checked) -> {
                if (checked) {
                    rule.icon = icon;
                }
            });
            icons.addView(chip);
        }
    }

    private void setUpTimes() {
        Button start = findViewById(R.id.ruleStart);
        Button end = findViewById(R.id.ruleEnd);
        start.setOnClickListener(v -> pickTime(true));
        end.setOnClickListener(v -> pickTime(false));
        showTimes();
    }

    private void showTimes() {
        Button start = findViewById(R.id.ruleStart);
        Button end = findViewById(R.id.ruleEnd);
        start.setText(getString(R.string.rule_start, RuleText.time(rule.startMinute)));
        end.setText(getString(R.string.rule_end, RuleText.time(rule.endMinute)));
    }

    /** Soatni 24 soatlik ko'rinishda tanlatadi. */
    private void pickTime(boolean start) {
        int minute = start ? rule.startMinute : rule.endMinute;
        MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setHour(minute / 60)
                .setMinute(minute % 60)
                .setTitleText(start ? getString(R.string.rule_start, "")
                        : getString(R.string.rule_end, ""))
                .build();
        picker.addOnPositiveButtonClickListener(v -> {
            int chosen = picker.getHour() * 60 + picker.getMinute();
            if (start) {
                rule.startMinute = chosen;
            } else {
                rule.endMinute = chosen;
            }
            showTimes();
        });
        picker.show(getSupportFragmentManager(), "time");
    }

    private void setUpDays() {
        ChipGroup group = findViewById(R.id.ruleDays);
        String[] names = getResources().getStringArray(R.array.weekdays_short);
        String[] full = getResources().getStringArray(R.array.weekdays);
        for (int day : RuleText.WEEK_ORDER) {
            Chip chip = (Chip) getLayoutInflater().inflate(R.layout.chip_choice, group, false);
            chip.setText(names[day - 1]);
            chip.setContentDescription(full[day - 1]);
            chip.setCheckable(true);
            chip.setChecked(rule.isOn(day));
            chip.setOnCheckedChangeListener((button, checked) -> {
                if (checked) {
                    rule.days |= 1 << day;
                } else {
                    rule.days &= ~(1 << day);
                }
                findViewById(R.id.ruleDaysError).setVisibility(View.GONE);
            });
            group.addView(chip);
        }
    }

    /** "3 ta ilova: Instagram, TikTok, YouTube". */
    private void showApps() {
        TextView text = findViewById(R.id.ruleAppsText);
        PackageManager pm = getPackageManager();
        List<String> names = new ArrayList<>();
        for (String pkg : rule.apps) {
            try {
                names.add(pm.getApplicationInfo(pkg, 0).loadLabel(pm).toString());
            } catch (PackageManager.NameNotFoundException e) {
                // O'chirib yuborilgan ilova: ko'rsatmaymiz.
            }
        }
        Collections.sort(names);
        text.setText(names.isEmpty() ? getString(R.string.quick_apps_none)
                : getString(R.string.rule_apps, names.size()) + ": " + String.join(", ", names));
    }

    private void save() {
        boolean ok = true;
        TextInputEditText name = findViewById(R.id.ruleName);
        TextInputLayout nameLayout = findViewById(R.id.ruleNameLayout);
        rule.name = String.valueOf(name.getText()).trim();
        nameLayout.setError(rule.name.isEmpty() ? getString(R.string.rule_name_error) : null);
        ok &= !rule.name.isEmpty();

        if (rule.apps.isEmpty()) {
            TextView apps = findViewById(R.id.ruleAppsText);
            apps.setText(R.string.rule_apps_error);
            ok = false;
        }
        if ((rule.days & BlockRule.EVERY_DAY) == 0) {
            findViewById(R.id.ruleDaysError).setVisibility(View.VISIBLE);
            ok = false;
        }
        if (rule.type == BlockRule.Type.OPEN_LIMIT) {
            TextInputEditText opens = findViewById(R.id.ruleOpens);
            TextInputLayout opensLayout = findViewById(R.id.ruleOpensLayout);
            int max = parseOpens(String.valueOf(opens.getText()));
            opensLayout.setError(max < 0 ? getString(R.string.rule_opens_error) : null);
            if (max < 0) {
                ok = false;
            } else {
                rule.maxOpens = max;
            }
        }
        if (!ok) {
            return;
        }
        MaterialSwitch enabled = findViewById(R.id.ruleEnabled);
        rule.enabled = enabled.isChecked();
        store.save(rule);
        finish();
    }

    /** 1 dan 100 gacha son, aks holda -1. */
    static int parseOpens(String text) {
        try {
            int value = Integer.parseInt(text.trim());
            return value >= 1 && value <= 100 ? value : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
