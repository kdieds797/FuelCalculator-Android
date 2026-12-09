package com.example.calculatortopliva;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class LoginActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        String savedName = prefs.getString("user_name", null);
        if (savedName != null) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        EditText etUsername = findViewById(R.id.etUsername);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnGuest = findViewById(R.id.btnGuest);

        btnLogin.setOnClickListener(v -> {
            String name = etUsername.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(this, "Введите имя", Toast.LENGTH_SHORT).show();
                return;
            }
            prefs.edit().putString("user_name", name).apply();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        btnGuest.setOnClickListener(v -> {
            prefs.edit().putString("user_name", "Гость").apply();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
    }
}