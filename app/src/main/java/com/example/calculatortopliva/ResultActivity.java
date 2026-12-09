package com.example.calculatortopliva;

import android.app.Activity;
import android.content.Intent;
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

import java.util.Locale;

public class ResultActivity extends Activity {

    private int BG, CARD, ACCENT, WHITE, MUTED, BORDER, WARNING;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean isLight = prefs.getBoolean("is_light_theme", false);

        if (isLight) {
            BG = Color.parseColor("#F5F7FA");
            CARD = Color.WHITE;
            WHITE = Color.parseColor("#12161D");
            MUTED = Color.parseColor("#5A6879");
            BORDER = Color.parseColor("#E0E4EB");
            ACCENT = Color.parseColor("#00AA8C");
            WARNING = Color.parseColor("#FF8C00");
        } else {
            BG = Color.parseColor("#12161D");
            CARD = Color.parseColor("#232A35");
            WHITE = Color.WHITE;
            MUTED = Color.parseColor("#AAB4C3");
            BORDER = Color.parseColor("#354150");
            ACCENT = Color.parseColor("#00AA8C");
            WARNING = Color.parseColor("#FFAA46");
        }

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        Intent data = getIntent();
        String carName = data.getStringExtra("carName");
        String year = data.getStringExtra("carYear");
        String fuel = data.getStringExtra("fuel");
        double distance = data.getDoubleExtra("distance", 0);
        double liters = data.getDoubleExtra("liters", 0);
        double cost = data.getDoubleExtra("cost", 0);
        double remaining = data.getDoubleExtra("remaining", 0);
        double range = data.getDoubleExtra("range", 0);
        double fuelPrice = data.getDoubleExtra("fuelPrice", 0);
        double consumption = data.getDoubleExtra("consumption", 0);
        double currentFuel = data.getDoubleExtra("currentFuel", 0);

        createScreen(carName, year, fuel, distance, liters, cost, remaining, range, fuelPrice, consumption, currentFuel);
    }

    private void createScreen(String carName, String year, String fuel, double distance, double liters, double cost, double remaining, double range, double fuelPrice, double consumption, double currentFuel) {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundResource(R.drawable.background);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(28), dp(22), dp(24));
        root.setBackgroundColor(BG);
        scroll.addView(root);

        TextView title = text("РЕЗУЛЬТАТ ПОЕЗДКИ", 24, true);
        title.setTextColor(ACCENT);
        title.setGravity(Gravity.CENTER);
        root.addView(title);
        space(root, 22);

        LinearLayout carCard = card(root);
        TextView carTitle = text("ВАШ АВТОМОБИЛЬ", 13, true);
        carTitle.setTextColor(ACCENT);
        carCard.addView(carTitle);
        space(carCard, 12);

        TextView carInfo = text(safe(carName) + "\nГод выпуска: " + safe(year), 17, true);
        carInfo.setLineSpacing(dp(5), 1f);
        carCard.addView(carInfo);
        space(carCard, 12);

        TextView fuelInfo = text("Тип топлива: " + safe(fuel), 15, false);
        fuelInfo.setTextColor(MUTED);
        carCard.addView(fuelInfo);
        space(root, 18);

        LinearLayout mainCard = card(root);
        mainCard.setBackground(roundBackground(ACCENT, 18));
        TextView costTitle = text("СТОИМОСТЬ ПОЕЗДКИ", 14, true);
        costTitle.setGravity(Gravity.CENTER);
        mainCard.addView(costTitle);
        space(mainCard, 8);

        TextView costValue = text(format(cost) + " ₽", 34, true);
        costValue.setGravity(Gravity.CENTER);
        mainCard.addView(costValue);
        space(root, 18);

        TextView detailsTitle = text("ПОДРОБНОСТИ РАСЧЁТА", 17, true);
        detailsTitle.setTextColor(ACCENT);
        root.addView(detailsTitle);
        space(root, 10);

        LinearLayout detailsCard = card(root);
        addResult(detailsCard, "Расстояние поездки", format(distance) + " км");
        addResult(detailsCard, "Средний расход", format(consumption) + " л / 100 км");
        addResult(detailsCard, "Необходимое топливо", format(liters) + " л");
        addResult(detailsCard, "Цена за литр", format(fuelPrice) + " ₽");
        addResult(detailsCard, "Топливо до поездки", format(currentFuel) + " л");
        addResult(detailsCard, "Остаток после поездки", format(remaining) + " л");
        addResult(detailsCard, "Примерный запас хода", format(range) + " км");
        space(root, 18);

        LinearLayout statusCard = card(root);
        if (remaining < 0) {
            TextView warningTitle = text("ВНИМАНИЕ", 16, true);
            warningTitle.setTextColor(WARNING);
            statusCard.addView(warningTitle);
            space(statusCard, 8);
            TextView warningText = text("Топлива в баке недостаточно для этой поездки. Необходимо дозаправиться.", 14, false);
            warningText.setTextColor(MUTED);
            statusCard.addView(warningText);
        } else {
            TextView successTitle = text("РАСЧЁТ ВЫПОЛНЕН", 16, true);
            successTitle.setTextColor(ACCENT);
            statusCard.addView(successTitle);
            space(statusCard, 8);
            TextView successText = text("Расчёт выполнен для топлива: " + safe(fuel), 14, false);
            successText.setTextColor(MUTED);
            statusCard.addView(successText);
        }
        space(root, 24);

        Button back = button("НАЗАД К ПАРАМЕТРАМ", CARD);
        root.addView(back);
        space(root, 12);

        Button home = button("НА ГЛАВНЫЙ ЭКРАН", ACCENT);
        root.addView(home);

        back.setOnClickListener(v -> finish());
        home.setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        setContentView(scroll);
    }

    private LinearLayout card(LinearLayout parent) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(18), dp(17), dp(18), dp(17));
        layout.setBackground(roundBackground(CARD, 16));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        parent.addView(layout, params);
        return layout;
    }

    private void addResult(LinearLayout root, String label, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, dp(11), 0, dp(11));

        TextView name = text(label, 14, false);
        name.setTextColor(MUTED);
        row.addView(name);
        space(row, 4);

        TextView result = text(value, 17, true);
        if (label.equals("Стоимость поездки") || label.equals("Примерный запас хода")) {
            result.setTextColor(ACCENT);
        }
        row.addView(result);
        root.addView(row);

        View divider = new View(this);
        divider.setBackgroundColor(BORDER);
        root.addView(divider, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));
    }

    private TextView text(String value, int size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextColor(WHITE);
        t.setTextSize(size);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    private Button button(String value, int color) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(Color.WHITE);
        b.setTextSize(14);
        b.setTypeface(null, Typeface.BOLD);
        b.setAllCaps(false);
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(dp(58));
        b.setPadding(dp(12), 0, dp(12), 0);
        b.setBackground(roundBackground(color, 14));
        b.setBackgroundTintList(null);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(58));
        b.setLayoutParams(params);
        return b;
    }

    private GradientDrawable roundBackground(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private void space(LinearLayout layout, int height) {
        View v = new View(this);
        layout.addView(v, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(height)));
    }

    private String format(double value) { return String.format(Locale.getDefault(), "%.2f", value); }
    private String safe(String value) { return value == null ? "—" : value; }
    private int dp(int value) { return (int) (value * getResources().getDisplayMetrics().density + 0.5f); }
}