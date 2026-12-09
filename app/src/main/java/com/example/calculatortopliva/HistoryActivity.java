package com.example.calculatortopliva;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.calculatortopliva.database.DatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryActivity extends Activity {

    private int BG, CARD, ACCENT, WHITE, MUTED;
    private LinearLayout listContainer;
    private TextView emptyText;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Проверяем тему (хотя мы оставили общий фон для всех)
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean isLight = prefs.getBoolean("is_light_theme", false);

        if (isLight) {
            BG = Color.parseColor("#F5F7FA");
            CARD = Color.WHITE;
            WHITE = Color.parseColor("#12161D");
            MUTED = Color.parseColor("#5A6879");
            ACCENT = Color.parseColor("#00AA8C");
        } else {
            BG = Color.parseColor("#12161D");
            CARD = Color.parseColor("#232A35");
            WHITE = Color.WHITE;
            MUTED = Color.parseColor("#AAB4C3");
            ACCENT = Color.parseColor("#00AA8C");
        }

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        dbHelper = new DatabaseHelper(this);
        createScreen();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHistory();
    }

    private void createScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(40), dp(22), dp(24));
        root.setBackgroundColor(BG);
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("ИСТОРИЯ ПОЕЗДОК");
        title.setTextColor(WHITE);
        title.setTextSize(24);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);
        space(root, 24);

        emptyText = new TextView(this);
        emptyText.setText("Пока нет сохранённых поездок.\nСделайте первый расчёт.");
        emptyText.setTextColor(MUTED);
        emptyText.setTextSize(15);
        emptyText.setGravity(Gravity.CENTER);
        emptyText.setVisibility(View.GONE);
        root.addView(emptyText);

        listContainer = new LinearLayout(this);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        root.addView(listContainer);
        space(root, 24);

        // --- КНОПКА ОЧИСТКИ ИСТОРИИ ---
        Button btnClear = new Button(this);
        btnClear.setText("ОЧИСТИТЬ ИСТОРИЮ");
        btnClear.setTextColor(Color.WHITE);
        btnClear.setTextSize(16);
        btnClear.setTypeface(null, Typeface.BOLD);
        btnClear.setAllCaps(false);
        btnClear.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#E53935"))); // Красный цвет для удаления
        btnClear.setOnClickListener(v -> showClearConfirmation());
        root.addView(btnClear);
        space(root, 12);

        Button back = new Button(this);
        back.setText("НАЗАД");
        back.setTextColor(Color.WHITE);
        back.setTextSize(16);
        back.setTypeface(null, Typeface.BOLD);
        back.setAllCaps(false);
        back.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        back.setOnClickListener(v -> finish());
        root.addView(back);

        setContentView(scroll);
    }

    // Диалоговое окно для подтверждения удаления
    private void showClearConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Очистка истории")
                .setMessage("Вы уверены, что хотите удалить все сохранённые поездки? Это действие нельзя отменить.")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    dbHelper.clearAllTrips(); // Вызываем метод из БД
                    Toast.makeText(this, "История очищена", Toast.LENGTH_SHORT).show();
                    loadHistory(); // Обновляем экран (он станет пустым)
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void loadHistory() {
        listContainer.removeAllViews();
        List<DatabaseHelper.TripRecord> trips = dbHelper.getAllTrips();

        if (trips.isEmpty()) {
            emptyText.setVisibility(View.VISIBLE);
            return;
        }

        emptyText.setVisibility(View.GONE);
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy  HH:mm", Locale.getDefault());

        for (DatabaseHelper.TripRecord t : trips) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(16), dp(14), dp(16), dp(14));
            card.setBackground(roundBackground(CARD, 12));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = dp(10);
            card.setLayoutParams(params);

            TextView dateView = new TextView(this);
            dateView.setText(sdf.format(new Date(t.date)));
            dateView.setTextColor(MUTED);
            dateView.setTextSize(12);
            card.addView(dateView);

            TextView carView = new TextView(this);
            carView.setText(t.carName);
            carView.setTextColor(WHITE);
            carView.setTextSize(16);
            carView.setTypeface(null, Typeface.BOLD);
            carView.setPadding(0, dp(4), 0, dp(6));
            card.addView(carView);

            TextView detail = new TextView(this);
            detail.setText(String.format(Locale.getDefault(), "%.1f км  •  %.2f л  •  %.2f ₽", t.distance, t.liters, t.cost));
            detail.setTextColor(ACCENT);
            detail.setTextSize(14);
            card.addView(detail);

            TextView fuelView = new TextView(this);
            fuelView.setText("Топливо: " + t.fuel);
            fuelView.setTextColor(MUTED);
            fuelView.setTextSize(13);
            fuelView.setPadding(0, dp(4), 0, 0);
            card.addView(fuelView);

            listContainer.addView(card);
        }
    }

    private GradientDrawable roundBackground(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private void space(LinearLayout layout, int height) {
        View v = new View(this);
        layout.addView(v, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(height)));
    }

    private int dp(int value) { return (int) (value * getResources().getDisplayMetrics().density + 0.5f); }
}