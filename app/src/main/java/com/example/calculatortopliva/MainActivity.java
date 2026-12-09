package com.example.calculatortopliva;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private Button btnStart;
    private LinearLayout btnHistory, btnShare, btnStations;
    private ImageButton btnThemeToggle, btnProfile;
    private TextView tvWelcome;
    private boolean isLight = false;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        isLight = prefs.getBoolean("is_light_theme", false);

        btnStart = findViewById(R.id.btnStart);
        btnHistory = findViewById(R.id.btnHistory);
        btnShare = findViewById(R.id.btnShare);
        btnStations = findViewById(R.id.btnStations);
        btnThemeToggle = findViewById(R.id.btnThemeToggle);
        btnProfile = findViewById(R.id.btnProfile);
        tvWelcome = findViewById(R.id.tvWelcome);

        updateWelcomeText();
        applyThemeIcon();

        btnThemeToggle.setOnClickListener(v -> {
            isLight = !isLight;
            prefs.edit().putBoolean("is_light_theme", isLight).apply();
            applyThemeIcon();
            recreate();
        });

        btnProfile.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ProfileActivity.class)));
        btnStart.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, CarActivity.class)));
        btnHistory.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, HistoryActivity.class)));
        btnStations.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, StationsActivity.class)));
        btnShare.setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Попробуй приложение «Калькулятор топлива»!");
            startActivity(Intent.createChooser(shareIntent, "Поделиться приложением"));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateWelcomeText();
    }

    private void updateWelcomeText() {
        String userName = prefs.getString("user_name", "Гость");
        if (!userName.equals("Гость")) {
            tvWelcome.setText("ПРИВЕТ, " + userName.toUpperCase() + "!");
        } else {
            tvWelcome.setText("КАЛЬКУЛЯТОР ТОПЛИВА");
        }
    }

    private void applyThemeIcon() {
        if (isLight) {
            btnThemeToggle.setImageResource(R.drawable.ic_sun);
        } else {
            btnThemeToggle.setImageResource(R.drawable.ic_moon);
        }
    }
}