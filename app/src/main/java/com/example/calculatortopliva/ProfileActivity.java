package com.example.calculatortopliva;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

public class ProfileActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        String userName = prefs.getString("user_name", "Гость");

        TextView tvName = findViewById(R.id.tvProfileName);
        tvName.setText("Профиль: " + userName);

        Button btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> {
            prefs.edit().remove("user_name").apply(); // Стираем имя
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        Button btnBack = findViewById(R.id.btnBackProfile);
        btnBack.setOnClickListener(v -> finish());
    }
}