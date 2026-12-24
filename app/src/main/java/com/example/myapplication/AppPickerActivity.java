package com.example.myapplication;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Tezkor bloklash uchun ilovalarni tanlash: qidiruv, checkbox, "hammasini tanlash". */
public class AppPickerActivity extends AppCompatActivity {

    // Jadval uchun ochilganda: boshlang'ich tanlov shu yerda keladi va natija qaytariladi.
    private static final String EXTRA_SELECTED = "selected";

    /** Jadval tahrirlash ekrani uchun: tanlovni natija sifatida qaytaradi. */
    static Intent createIntent(Context context, Set<String> selected) {
        return new Intent(context, AppPickerActivity.class)
                .putStringArrayListExtra(EXTRA_SELECTED, new ArrayList<>(selected));
    }

    static List<String> readResult(Intent data) {
        List<String> list = data.getStringArrayListExtra(EXTRA_SELECTED);
        return list == null ? Collections.emptyList() : list;
    }

    private boolean resultMode;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final PickAdapter adapter = new PickAdapter();

    private BlockStore blockStore;
    private List<AppInfo> allApps = Collections.emptyList();
    private final List<AppInfo> shown = new ArrayList<>();
    private final Set<String> selected = new HashSet<>();
    private String query = "";

    private CheckBox selectAll;
    private Button save;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_app_picker);
        SystemBars.updateIcons(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.pickerRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        blockStore = new BlockStore(this);
        List<String> initial = getIntent().getStringArrayListExtra(EXTRA_SELECTED);
        resultMode = initial != null;
        selected.addAll(resultMode ? initial : blockStore.getQuickApps());

        RecyclerView list = findViewById(R.id.pickerList);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        selectAll = findViewById(R.id.pickerSelectAll);
        // Faqat foydalanuvchi bosganda ishlaydi (kod o'zgartirganda emas).
        selectAll.setOnClickListener(v -> {
            for (AppInfo app : shown) {
                if (selectAll.isChecked()) {
                    selected.add(app.packageName);
                } else {
                    selected.remove(app.packageName);
                }
            }
            refresh();
        });

        TextView search = findViewById(R.id.pickerSearch);
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                query = s.toString().trim().toLowerCase(Locale.getDefault());
                filter();
            }
        });

        save = findViewById(R.id.pickerSave);
        save.setOnClickListener(v -> {
            // Ro'yxatda yo'q (o'chirilgan) ilovalar tanlovda qolib ketmasin.
            Set<String> installed = new HashSet<>();
            for (AppInfo app : allApps) {
                installed.add(app.packageName);
            }
            selected.retainAll(installed);
            if (resultMode) {
                setResult(RESULT_OK, new Intent().putStringArrayListExtra(EXTRA_SELECTED,
                        new ArrayList<>(selected)));
            } else {
                blockStore.setQuickApps(selected);
            }
            finish();
        });
        updateSaveButton();

        executor.execute(() -> {
            List<AppInfo> apps = AppRepository.loadApps(this);
            runOnUiThread(() -> {
                allApps = apps;
                filter();
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    /** Qidiruv matniga mos ilovalarni ko'rsatadi. */
    private void filter() {
        shown.clear();
        for (AppInfo app : allApps) {
            if (query.isEmpty() || app.name.toLowerCase(Locale.getDefault()).contains(query)) {
                shown.add(app);
            }
        }
        findViewById(R.id.pickerEmpty).setVisibility(
                shown.isEmpty() && !allApps.isEmpty() ? View.VISIBLE : View.GONE);
        refresh();
    }

    // Tanlov yoki qidiruv o'zgarsa, ko'rinib turgan qatorlarning hammasi yangilanadi.
    @SuppressLint("NotifyDataSetChanged")
    private void refresh() {
        adapter.notifyDataSetChanged();
        boolean all = !shown.isEmpty();
        for (AppInfo app : shown) {
            all &= selected.contains(app.packageName);
        }
        selectAll.setChecked(all);
        selectAll.setEnabled(!shown.isEmpty());
        updateSaveButton();
    }

    private void updateSaveButton() {
        save.setText(getString(R.string.picker_save, selected.size()));
    }

    private class PickAdapter extends RecyclerView.Adapter<PickHolder> {

        @NonNull
        @Override
        public PickHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new PickHolder(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_pick_app, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull PickHolder holder, int position) {
            AppInfo app = shown.get(position);
            boolean checked = selected.contains(app.packageName);
            holder.icon.setImageDrawable(app.icon);
            holder.name.setText(app.name);
            holder.check.setChecked(checked);
            // TalkBack qatorni "YouTube, belgilash katakchasi, belgilangan" deb o'qiydi.
            holder.itemView.setContentDescription(app.name);
            holder.itemView.setAccessibilityDelegate(new View.AccessibilityDelegate() {
                @Override
                public void onInitializeAccessibilityNodeInfo(@NonNull View host,
                        @NonNull android.view.accessibility.AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    info.setClassName(CheckBox.class.getName());
                    info.setCheckable(true);
                    info.setChecked(selected.contains(app.packageName));
                }
            });
            holder.itemView.setOnClickListener(v -> {
                if (!selected.remove(app.packageName)) {
                    selected.add(app.packageName);
                }
                refresh();
            });
        }

        @Override
        public int getItemCount() {
            return shown.size();
        }
    }

    private static class PickHolder extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView name;
        final CheckBox check;

        PickHolder(@NonNull View view) {
            super(view);
            icon = view.findViewById(R.id.pickIcon);
            name = view.findViewById(R.id.pickName);
            check = view.findViewById(R.id.pickCheck);
        }
    }
}
