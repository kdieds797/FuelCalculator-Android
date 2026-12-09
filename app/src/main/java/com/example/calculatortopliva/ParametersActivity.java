package com.example.calculatortopliva;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.Fragment;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.calculatortopliva.database.DatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ParametersActivity extends Activity {

    private int BG, PANEL, ACCENT, CARD, WHITE, MUTED;
    private EditText distanceInput, fuelInput, priceInput;
    private String brand, model, year, engine, fuel;
    private double consumption, tank;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Проверка темы
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean isLight = prefs.getBoolean("is_light_theme", false);

        if (isLight) {
            BG = Color.parseColor("#F5F7FA");
            PANEL = Color.WHITE;
            CARD = Color.WHITE;
            WHITE = Color.parseColor("#12161D"); // Темный текст
            MUTED = Color.parseColor("#5A6879");
            ACCENT = Color.parseColor("#00AA8C");
        } else {
            BG = Color.parseColor("#12161D");
            PANEL = Color.parseColor("#232A35");
            CARD = Color.parseColor("#232A35");
            WHITE = Color.WHITE;
            MUTED = Color.parseColor("#AAB4C3");
            ACCENT = Color.parseColor("#00AA8C");
        }

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        Intent data = getIntent();
        brand = data.getStringExtra("carBrand");
        model = data.getStringExtra("carModel");
        year = data.getStringExtra("carYear");
        engine = data.getStringExtra("carEngine");
        fuel = data.getStringExtra("carFuel");

        consumption = getNumericExtra(data, "carConsumption", 0);
        tank = getNumericExtra(data, "carTank", 0);

        if (!isValidFuel(fuel)) {
            Toast.makeText(this, "Ошибка типа топлива: " + safe(fuel), Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        createScreen();
    }

    private boolean isValidFuel(String value) {
        if (value == null) return false;
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        return normalized.equals("ДТ") || normalized.equals("ДТ-Л (ЛЕТО)") || normalized.equals("ДТ-З (ЗИМА)")
                || normalized.equals("ДТ-Л") || normalized.equals("ДТ-З") || normalized.equals("АИ-92")
                || normalized.equals("АИ-95") || normalized.equals("АИ-98") || normalized.equals("АИ-100");
    }

    private double getNumericExtra(Intent intent, String key, double defaultValue) {
        Bundle extras = intent.getExtras();
        if (extras == null || !extras.containsKey(key)) return defaultValue;
        Object value = extras.get(key);
        if (value instanceof Number) return ((Number) value).doubleValue();
        if (value instanceof String) {
            try { return Double.parseDouble(((String) value).trim().replace(",", ".")); }
            catch (Exception ignored) { return defaultValue; }
        }
        return defaultValue;
    }

    private void createScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundResource(R.drawable.background);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(30, 30, 30, 30);
        scroll.addView(root);

        TextView title = text("Параметры поездки", 26, true);
        title.setGravity(Gravity.CENTER);
        root.addView(title);
        space(root, 25);

        root.addView(text("Выбранный автомобиль", 19, true));
        root.addView(text(safe(brand) + " " + safe(model) + "\nГод: " + safe(year) + "\nДвигатель: " + safe(engine), 16, false));
        space(root, 18);

        root.addView(text("Тип топлива: " + safe(fuel), 20, true));
        space(root, 10);
        root.addView(text(String.format(Locale.getDefault(), "Средний расход: %.1f л / 100 км", consumption), 16, false));

        if (tank > 0) root.addView(text(String.format(Locale.getDefault(), "Объём бака: %.0f л", tank), 16, false));
        else root.addView(text("Объём бака: не указан", 16, false));

        space(root, 25);

        root.addView(text("Расстояние поездки (км)", 16, true));
        distanceInput = input("Например, 350");
        root.addView(distanceInput);
        space(root, 15);

        root.addView(text("Топливо в баке сейчас (литры)", 16, true));
        fuelInput = input("Например, 30");
        root.addView(fuelInput);
        space(root, 15);

        root.addView(text("Цена за литр топлива (₽)", 16, true));
        priceInput = input("Например, 62.50");
        root.addView(priceInput);
        space(root, 25);

        Button calculate = button("Рассчитать поездку");
        root.addView(calculate);
        space(root, 12);

        Button back = button("Назад");
        root.addView(back);
        space(root, 30);

        FrameLayout fragmentContainer = new FrameLayout(this);
        fragmentContainer.setId(View.generateViewId());
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        fragmentContainer.setLayoutParams(fp);
        root.addView(fragmentContainer);

        if (getFragmentManager().findFragmentById(fragmentContainer.getId()) == null) {
            getFragmentManager().beginTransaction().replace(fragmentContainer.getId(), new HistoryFragment()).commit();
        }

        calculate.setOnClickListener(v -> calculateTrip());
        back.setOnClickListener(v -> finish());
        setContentView(scroll);
    }

    private void calculateTrip() {
        try {
            double distance = parse(distanceInput.getText().toString());
            double currentFuel = parse(fuelInput.getText().toString());
            double price = parse(priceInput.getText().toString());

            if (distance <= 0 || currentFuel < 0 || price <= 0) {
                Toast.makeText(this, "Проверьте введённые значения", Toast.LENGTH_SHORT).show();
                return;
            }

            if (consumption <= 0) {
                Toast.makeText(this, "Не удалось определить расход автомобиля", Toast.LENGTH_LONG).show();
                return;
            }

            if (tank > 0 && currentFuel > tank + 0.01) {
                Toast.makeText(this, String.format(Locale.getDefault(), "В баке не может быть больше %.0f л", tank), Toast.LENGTH_LONG).show();
                return;
            }

            double tripLiters = distance * consumption / 100.0;
            double tripCost = tripLiters * price;
            double remaining = currentFuel - tripLiters;
            double range = remaining > 0 ? remaining / consumption * 100.0 : 0;

            DatabaseHelper dbHelper = new DatabaseHelper(this);
            dbHelper.saveTrip(safe(brand) + " " + safe(model) + " " + safe(engine), fuel, distance, tripLiters, tripCost, remaining);

            AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
            Intent intentReminder = new Intent(this, ReminderReceiver.class);
            intentReminder.putExtra("message", "Поездка на " + distance + " км добавлена в историю!");
            PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 0, intentReminder, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            alarmManager.set(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + 10000, pendingIntent);

            Intent intent = new Intent(ParametersActivity.this, ResultActivity.class);
            intent.putExtra("carName", safe(brand) + " " + safe(model) + " " + safe(engine));
            intent.putExtra("carBrand", safe(brand));
            intent.putExtra("carModel", safe(model));
            intent.putExtra("carYear", safe(year));
            intent.putExtra("carEngine", safe(engine));
            intent.putExtra("fuel", fuel);
            intent.putExtra("distance", distance);
            intent.putExtra("liters", tripLiters);
            intent.putExtra("cost", tripCost);
            intent.putExtra("remaining", remaining);
            intent.putExtra("range", range);
            intent.putExtra("fuelPrice", price);
            intent.putExtra("consumption", consumption);
            intent.putExtra("currentFuel", currentFuel);
            intent.putExtra("carTank", tank);

            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Введите корректные числовые значения", Toast.LENGTH_SHORT).show();
        }
    }

    private double parse(String value) { return Double.parseDouble(value.trim().replace(",", ".")); }
    private String safe(String value) { return value == null ? "" : value; }

    private EditText input(String hint) {
        EditText edit = new EditText(this);
        edit.setHint(hint);
        edit.setHintTextColor(MUTED);
        edit.setTextColor(WHITE);
        edit.setTextSize(17);
        edit.setSingleLine(true);
        edit.setInputType(8194);
        edit.setPadding(18, 12, 18, 12);
        edit.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        return edit;
    }

    private TextView text(String value, int size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextColor(WHITE);
        t.setTextSize(size);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    private Button button(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(Color.WHITE);
        b.setTextSize(16);
        b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        return b;
    }

    private void space(LinearLayout layout, int height) {
        View v = new View(this);
        layout.addView(v, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, height));
    }

    // =====================================================================
    // ВСТРОЕННЫЙ ФРАГМЕНТ ИСТОРИИ
    // =====================================================================
    public static class HistoryFragment extends Fragment {
        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
            Activity act = getActivity();
            boolean isLight = act.getSharedPreferences("app_prefs", MODE_PRIVATE).getBoolean("is_light_theme", false);

            int bg = isLight ? Color.parseColor("#F5F7FA") : Color.parseColor("#12161D");
            int card = isLight ? Color.WHITE : Color.parseColor("#232A35");
            int accent = Color.parseColor("#00AA8C");
            int white = isLight ? Color.parseColor("#12161D") : Color.WHITE;
            int muted = isLight ? Color.parseColor("#5A6879") : Color.parseColor("#AAB4C3");

            LinearLayout root = new LinearLayout(act);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(bg);
            root.setPadding(dp(0), dp(8), dp(0), dp(8));

            TextView title = new TextView(act);
            title.setText("ПОСЛЕДНИЕ РАСЧЁТЫ");
            title.setTextColor(white);
            title.setTextSize(18);
            title.setTypeface(null, Typeface.BOLD);
            title.setGravity(Gravity.CENTER);
            root.addView(title);

            space(root, dp(12));

            DatabaseHelper db = new DatabaseHelper(act);
            List<DatabaseHelper.TripRecord> trips = db.getAllTrips();

            if (trips.isEmpty()) {
                TextView empty = new TextView(act);
                empty.setText("Пока нет сохранённых поездок.");
                empty.setTextColor(muted);
                empty.setTextSize(14);
                empty.setGravity(Gravity.CENTER);
                root.addView(empty);
                return root;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
            int limit = Math.min(trips.size(), 5);

            for (int i = 0; i < limit; i++) {
                DatabaseHelper.TripRecord t = trips.get(i);
                LinearLayout row = new LinearLayout(act);
                row.setOrientation(LinearLayout.VERTICAL);
                row.setPadding(dp(14), dp(12), dp(14), dp(12));
                row.setBackground(round(act, card, 12));

                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                params.bottomMargin = dp(8);
                row.setLayoutParams(params);

                TextView date = new TextView(act);
                date.setText(sdf.format(new Date(t.date)));
                date.setTextColor(muted);
                date.setTextSize(11);
                row.addView(date);

                TextView car = new TextView(act);
                car.setText(t.carName);
                car.setTextColor(white);
                car.setTextSize(15);
                car.setTypeface(null, Typeface.BOLD);
                row.addView(car);

                TextView detail = new TextView(act);
                detail.setText(String.format(Locale.getDefault(), "%.1f км • %.2f л • %.2f ₽", t.distance, t.liters, t.cost));
                detail.setTextColor(accent);
                detail.setTextSize(13);
                row.addView(detail);

                root.addView(row);
            }
            return root;
        }

        private GradientDrawable round(Activity act, int color, int radius) {
            GradientDrawable d = new GradientDrawable();
            d.setColor(color);
            d.setCornerRadius(dp(radius));
            return d;
        }

        private void space(LinearLayout layout, int height) {
            View v = new View(getActivity());
            layout.addView(v, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, height));
        }

        private int dp(int value) { return (int) (value * getResources().getDisplayMetrics().density + 0.5f); }
    }
}