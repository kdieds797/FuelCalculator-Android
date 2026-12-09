
package com.example.calculatortopliva;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

public class ResultActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String carName = getIntent().getStringExtra("carName");
        double distance = getIntent().getDoubleExtra("distance", 0);
        double liters = getIntent().getDoubleExtra("liters", 0);
        double cost = getIntent().getDoubleExtra("cost", 0);
        double remaining = getIntent().getDoubleExtra("remaining", 0);
        double range = getIntent().getDoubleExtra("range", 0);
        double price = getIntent().getDoubleExtra("fuelPrice", 0);
        double consumption = getIntent().getDoubleExtra("consumption", 0);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(25, 30, 25, 25);
        layout.setBackgroundColor(Color.rgb(16, 24, 32));

        TextView title = new TextView(this);
        title.setText("РЕЗУЛЬТАТ ПОЕЗДКИ");
        title.setTextColor(Color.WHITE);
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 20, 0, 30);

        TextView car = createText("Автомобиль: " + carName);
        TextView distanceText = createText(
                String.format(Locale.getDefault(),
                        "Расстояние: %.1f км", distance));

        TextView consumptionText = createText(
                String.format(Locale.getDefault(),
                        "Расход: %.1f л / 100 км", consumption));

        TextView litersText = createText(
                String.format(Locale.getDefault(),
                        "Потребуется топлива: %.2f л", liters));

        TextView priceText = createText(
                String.format(Locale.getDefault(),
                        "Цена за литр: %.2f ₽", price));

        TextView costText = createText(
                String.format(Locale.getDefault(),
                        "Стоимость поездки: %.2f ₽", cost));

        TextView remainingText = createText(
                String.format(Locale.getDefault(),
                        "Остаток топлива: %.2f л", remaining));

        TextView rangeText = createText(
                String.format(Locale.getDefault(),
                        "Запас хода от текущего топлива: %.1f км", range));

        Button backButton = new Button(this);
        backButton.setText("ВЕРНУТЬСЯ НА ГЛАВНУЮ");

        layout.addView(title);
        layout.addView(car);
        layout.addView(distanceText);
        layout.addView(consumptionText);
        layout.addView(litersText);
        layout.addView(priceText);
        layout.addView(costText);
        layout.addView(remainingText);
        layout.addView(rangeText);
        layout.addView(backButton);

        setContentView(layout);

        backButton.setOnClickListener(v -> finish());
    }

    private TextView createText(String value) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextColor(Color.WHITE);
        text.setTextSize(16);
        text.setPadding(15, 15, 15, 15);
        return text;
    }
}
