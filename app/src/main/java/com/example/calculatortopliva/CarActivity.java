package com.example.calculatortopliva;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class CarActivity extends Activity {

    private int CARD, ACCENT, WHITE, GRAY;

    private Spinner brandSpinner, engineSpinner, fuelSpinner;
    private TextView engineInfoText, consumptionText, tankText, fuelInfoText;

    private final String[] gasolineFuelTypes = {"АИ-92", "АИ-95", "АИ-98", "АИ-100"};
    private final String[] hybridFuelTypes = {"АИ-95", "АИ-100"};
    private final String[] dieselFuelTypes = {"ДТ-Л (лето)", "ДТ-З (зима)"};

    private final Map<String, ArrayList<CarOption>> catalog = new LinkedHashMap<>();
    private ArrayList<String> brands;
    private ArrayList<CarOption> currentCars;
    private CarOption selectedCar;

    private static class CarOption {
        String model, year, engine, fuel;
        double consumption;
        int tank;
        CarOption(String model, String year, String engine, String fuel, double consumption, int tank) {
            this.model = model; this.year = year; this.engine = engine;
            this.fuel = fuel; this.consumption = consumption; this.tank = tank;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        CARD = android.graphics.Color.parseColor("#232A35");
        WHITE = android.graphics.Color.WHITE;
        GRAY = android.graphics.Color.parseColor("#AAB4C3");
        ACCENT = android.graphics.Color.parseColor("#00AA8C");

        getWindow().setStatusBarColor(android.graphics.Color.parseColor("#12161D"));
        getWindow().setNavigationBarColor(android.graphics.Color.parseColor("#12161D"));

        createCatalog();
        createScreen();
    }

    private void createCatalog() {
        // --- AUDI ---
        add("Audi", "A3", "2024", "1.4 Turbo (Бензин)", "АИ-95", 6.5, 50);
        add("Audi", "A4", "2024", "2.0 Turbo (Бензин)", "АИ-95", 7.0, 58);
        add("Audi", "A6", "2024", "2.0 Turbo (Бензин)", "АИ-95", 7.5, 63);
        add("Audi", "Q5", "2024", "2.0 TDI (Дизель)", "ДТ", 6.5, 65);
        add("Audi", "Q7", "2024", "3.0 TDI (Дизель)", "ДТ", 7.5, 85);

        // --- BMW ---
        add("BMW", "320i", "2024", "2.0 Turbo (Бензин)", "АИ-95", 7.0, 59);
        add("BMW", "320d", "2024", "2.0 Diesel (Дизель)", "ДТ", 5.0, 59);
        add("BMW", "530i", "2024", "2.0 Turbo (Бензин)", "АИ-95", 7.5, 68);
        add("BMW", "530d", "2024", "3.0 Diesel (Дизель)", "ДТ", 6.0, 68);
        add("BMW", "X3", "2024", "2.0 Turbo (Бензин)", "АИ-95", 8.0, 65);
        add("BMW", "X5", "2024", "3.0 Turbo (Бензин)", "АИ-95", 10.0, 83);
        add("BMW", "X5", "2024", "3.0 Diesel (Дизель)", "ДТ", 7.5, 83);
        add("BMW", "X7", "2024", "3.0 Diesel (Дизель)", "ДТ", 8.5, 80);

        // --- BYD (ГИБРИДЫ) ---
        add("BYD", "Song Plus", "2024", "DM-i Hybrid", "Гибрид", 5.5, 60);
        add("BYD", "Qin Plus", "2024", "DM-i Hybrid", "Гибрид", 4.5, 48);

        // --- CADILLAC ---
        add("Cadillac", "XT5", "2023", "2.0 Turbo (Бензин)", "АИ-95", 9.5, 82);
        add("Cadillac", "Escalade", "2023", "6.2 (Бензин)", "АИ-95", 15.0, 91);

        // --- CHANGAN ---
        add("Changan", "CS35 Plus", "2024", "1.4 Turbo (Бензин)", "АИ-92", 7.5, 52);
        add("Changan", "CS55 Plus", "2024", "1.5 Turbo (Бензин)", "АИ-92", 8.0, 55);
        add("Changan", "UNI-K", "2024", "2.0 Turbo (Бензин)", "АИ-95", 10.0, 70);
        add("Changan", "UNI-T", "2024", "1.5 Turbo (Бензин)", "АИ-95", 7.5, 55);

        // --- CHERY ---
        add("Chery", "Tiggo 4 Pro", "2024", "1.5 (Бензин)", "АИ-92", 7.5, 51);
        add("Chery", "Tiggo 7 Pro", "2024", "1.5 Turbo (Бензин)", "АИ-92", 8.2, 51);
        add("Chery", "Tiggo 7 Pro Max", "2024", "1.6 Turbo (Бензин)", "АИ-95", 8.5, 51);
        add("Chery", "Tiggo 8 Pro", "2024", "1.6 Turbo (Бензин)", "АИ-95", 8.8, 51);
        add("Chery", "Tiggo 8 Pro Max", "2024", "2.0 Turbo (Бензин)", "АИ-95", 9.5, 57);
        add("Chery", "Arrizo 8", "2024", "1.6 Turbo (Бензин)", "АИ-95", 7.5, 50);

        // --- CHEVROLET ---
        add("Chevrolet", "Cruze", "2020", "1.6 (Бензин)", "АИ-92", 7.0, 60);
        add("Chevrolet", "Captiva", "2023", "1.5 Turbo (Бензин)", "АИ-95", 8.5, 52);
        add("Chevrolet", "Tahoe", "2023", "5.3 (Бензин)", "АИ-95", 14.0, 91);

        // --- EXEED ---
        add("Exeed", "LX", "2024", "1.5 Turbo (Бензин)", "АИ-95", 8.0, 51);
        add("Exeed", "TXL", "2024", "1.6 Turbo (Бензин)", "АИ-95", 9.0, 55);
        add("Exeed", "RX", "2024", "2.0 Turbo (Бензин)", "АИ-95", 9.5, 65);
        add("Exeed", "VX", "2024", "2.0 Turbo (Бензин)", "АИ-95", 10.5, 65);

        // --- FORD ---
        add("Ford", "Focus", "2022", "1.5 Turbo (Бензин)", "АИ-95", 6.5, 52);
        add("Ford", "Mondeo", "2022", "2.0 (Бензин)", "АИ-95", 8.0, 62);
        add("Ford", "Explorer", "2023", "2.3 Turbo (Бензин)", "АИ-95", 10.0, 70);
        add("Ford", "Ranger", "2023", "2.0 Diesel (Дизель)", "ДТ", 8.0, 80);

        // --- GEELY ---
        add("Geely", "Atlas", "2024", "1.5 Turbo (Бензин)", "АИ-95", 8.5, 54);
        add("Geely", "Atlas", "2024", "2.0 (Бензин)", "АИ-95", 9.0, 54);
        add("Geely", "Coolray", "2024", "1.5 Turbo (Бензин)", "АИ-95", 7.4, 45);
        add("Geely", "Monjaro", "2024", "2.0 Turbo (Бензин)", "АИ-95", 9.2, 62);
        add("Geely", "Tugella", "2023", "2.0 Turbo (Бензин)", "АИ-95", 9.5, 54);
        add("Geely", "Emgrand", "2023", "1.5 (Бензин)", "АИ-95", 6.8, 50);
        add("Geely", "Okavango", "2024", "2.0 Turbo (Бензин)", "АИ-95", 8.5, 60);

        // --- GENESIS ---
        add("Genesis", "G70", "2023", "2.0 Turbo (Бензин)", "АИ-95", 9.0, 60);
        add("Genesis", "G80", "2023", "2.5 Turbo (Бензин)", "АИ-95", 9.5, 65);
        add("Genesis", "GV80", "2023", "3.0 Diesel (Дизель)", "ДТ", 8.5, 80);

        // --- HAVAL ---
        add("Haval", "Jolion", "2024", "1.5 Turbo (Бензин)", "АИ-92", 8.0, 55);
        add("Haval", "F7", "2024", "1.5 Turbo (Бензин)", "АИ-95", 8.5, 56);
        add("Haval", "F7", "2024", "2.0 Turbo (Бензин)", "АИ-95", 9.5, 56);
        add("Haval", "Dargo", "2024", "2.0 Turbo (Бензин)", "АИ-95", 10.0, 60);
        add("Haval", "H9", "2024", "2.0 Turbo (Бензин)", "АИ-95", 12.0, 80);
        add("Haval", "H5", "2024", "2.0 Diesel (Дизель)", "ДТ", 9.5, 70);
        add("Haval", "H6", "2024", "2.0 Diesel (Дизель)", "ДТ", 7.5, 60);

        // --- HONDA ---
        add("Honda", "CR-V", "2023", "2.0 (Бензин)", "АИ-95", 7.5, 57);
        add("Honda", "Accord", "2023", "1.5 Turbo (Бензин)", "АИ-95", 7.0, 56);
        add("Honda", "Civic", "2023", "1.5 Turbo (Бензин)", "АИ-95", 6.5, 47);

        // --- HYUNDAI ---
        add("Hyundai", "Solaris", "2022", "1.6 (Бензин)", "АИ-92", 6.5, 50);
        add("Hyundai", "Tucson", "2023", "2.0 (Бензин)", "АИ-92", 8.5, 54);
        add("Hyundai", "Santa Fe", "2023", "2.5 (Бензин)", "АИ-95", 9.5, 67);
        add("Hyundai", "Santa Fe", "2023", "2.2 Diesel (Дизель)", "ДТ", 7.5, 67);

        // --- JETOUR ---
        add("Jetour", "Dashing", "2024", "1.5 Turbo (Бензин)", "АИ-92", 8.0, 57);
        add("Jetour", "X70 Plus", "2024", "1.6 Turbo (Бензин)", "АИ-95", 8.5, 57);
        add("Jetour", "T2", "2024", "2.0 Turbo (Бензин)", "АИ-95", 10.0, 70);

        // --- KIA ---
        add("Kia", "Rio", "2022", "1.6 (Бензин)", "АИ-92", 6.5, 50);
        add("Kia", "K5", "2023", "2.0 (Бензин)", "АИ-92", 7.5, 60);
        add("Kia", "Sportage", "2024", "2.0 (Бензин)", "АИ-92", 8.5, 54);
        add("Kia", "Sorento", "2024", "2.5 (Бензин)", "АИ-95", 9.5, 67);
        add("Kia", "Sorento", "2024", "2.2 Diesel (Дизель)", "ДТ", 7.5, 67);

        // --- LADA ---
        add("Lada", "Granta", "2024", "1.6 (Бензин)", "АИ-92", 7.0, 50);
        add("Lada", "Vesta", "2024", "1.6 (Бензин)", "АИ-92", 7.5, 55);
        add("Lada", "Vesta", "2024", "1.8 (Бензин)", "АИ-92", 7.8, 55);
        add("Lada", "Niva Legend", "2024", "1.7 (Бензин)", "АИ-92", 10.0, 42);
        add("Lada", "Niva Travel", "2024", "1.7 (Бензин)", "АИ-92", 10.5, 58);

        // --- LAND ROVER ---
        add("Land Rover", "Discovery", "2024", "3.0 Diesel (Дизель)", "ДТ", 8.5, 89);
        add("Land Rover", "Defender", "2024", "3.0 Diesel (Дизель)", "ДТ", 9.0, 90);
        add("Land Rover", "Range Rover", "2024", "3.0 Diesel (Дизель)", "ДТ", 9.0, 90);

        // --- LEXUS ---
        add("Lexus", "RX 350", "2024", "2.4 Turbo (Бензин)", "АИ-95", 9.5, 65);
        add("Lexus", "NX 250", "2024", "2.5 (Бензин)", "АИ-95", 7.5, 55);
        add("Lexus", "ES 250", "2024", "2.5 (Бензин)", "АИ-95", 7.0, 60);
        add("Lexus", "LX 600", "2024", "3.5 Turbo (Бензин)", "АИ-95", 13.0, 80);

        // --- LI AUTO (ГИБРИДЫ) ---
        add("Li Auto", "L6", "2024", "1.5 Hybrid", "Гибрид", 6.9, 60);
        add("Li Auto", "L7", "2024", "1.5 Hybrid", "Гибрид", 7.5, 65);
        add("Li Auto", "L8", "2024", "1.5 Hybrid", "Гибрид", 7.8, 65);
        add("Li Auto", "L9", "2024", "1.5 Hybrid", "Гибрид", 8.0, 65);

        // --- MAZDA ---
        add("Mazda", "CX-5", "2023", "2.0 (Бензин)", "АИ-95", 7.8, 56);
        add("Mazda", "CX-5", "2023", "2.5 (Бензин)", "АИ-95", 8.5, 56);
        add("Mazda", "CX-9", "2022", "2.5 Turbo (Бензин)", "АИ-95", 10.5, 72);
        add("Mazda", "6", "2021", "2.0 (Бензин)", "АИ-95", 7.0, 62);

        // --- MERCEDES-BENZ ---
        add("Mercedes-Benz", "C200", "2024", "2.0 Turbo (Бензин)", "АИ-95", 7.5, 66);
        add("Mercedes-Benz", "E200", "2024", "2.0 Turbo (Бензин)", "АИ-95", 7.5, 66);
        add("Mercedes-Benz", "E220d", "2024", "2.0 Diesel (Дизель)", "ДТ", 5.5, 66);
        add("Mercedes-Benz", "GLC", "2024", "2.0 Turbo (Бензин)", "АИ-95", 8.5, 62);
        add("Mercedes-Benz", "GLE", "2024", "3.0 Diesel (Дизель)", "ДТ", 7.5, 85);
        add("Mercedes-Benz", "GLS", "2024", "3.0 Diesel (Дизель)", "ДТ", 8.5, 90);

        // --- MITSUBISHI ---
        add("Mitsubishi", "Outlander", "2023", "2.0 (Бензин)", "АИ-92", 8.5, 60);
        add("Mitsubishi", "Outlander", "2023", "2.4 (Бензин)", "АИ-95", 9.0, 60);
        add("Mitsubishi", "Pajero Sport", "2023", "2.4 Diesel (Дизель)", "ДТ", 8.0, 68);
        add("Mitsubishi", "L200", "2023", "2.4 Diesel (Дизель)", "ДТ", 8.0, 75);

        // --- NISSAN ---
        add("Nissan", "Qashqai", "2023", "2.0 (Бензин)", "АИ-95", 8.0, 55);
        add("Nissan", "X-Trail", "2023", "2.0 (Бензин)", "АИ-95", 8.5, 60);
        add("Nissan", "Patrol", "2023", "5.6 (Бензин)", "АИ-95", 14.5, 97);
        add("Nissan", "Navara", "2023", "2.3 Diesel (Дизель)", "ДТ", 7.5, 80);

        // --- OMODA ---
        add("Omoda", "C5", "2024", "1.5 Turbo (Бензин)", "АИ-92", 7.5, 51);
        add("Omoda", "C5", "2024", "1.6 Turbo (Бензин)", "АИ-95", 8.0, 51);
        add("Omoda", "S5", "2024", "1.5 (Бензин)", "АИ-92", 6.5, 48);

        // --- RENAULT ---
        add("Renault", "Logan", "2022", "1.6 (Бензин)", "АИ-92", 7.0, 50);
        add("Renault", "Duster", "2023", "1.6 (Бензин)", "АИ-92", 7.5, 50);
        add("Renault", "Duster", "2023", "1.5 Diesel (Дизель)", "ДТ", 5.5, 50);
        add("Renault", "Arkana", "2023", "1.3 Turbo (Бензин)", "АИ-95", 7.5, 50);

        // --- SKODA ---
        add("Skoda", "Rapid", "2022", "1.6 (Бензин)", "АИ-92", 6.5, 55);
        add("Skoda", "Octavia", "2023", "1.4 Turbo (Бензин)", "АИ-95", 6.5, 50);
        add("Skoda", "Kodiaq", "2024", "2.0 Turbo (Бензин)", "АИ-95", 8.5, 58);
        add("Skoda", "Superb", "2023", "2.0 TDI (Дизель)", "ДТ", 5.5, 66);

        // --- TANK ---
        add("Tank", "300", "2024", "2.0 Turbo (Бензин)", "АИ-95", 11.5, 80);
        add("Tank", "400", "2024", "2.0 Turbo (Бензин)", "АИ-95", 10.5, 80);
        add("Tank", "500", "2024", "3.0 Turbo (Бензин)", "АИ-95", 12.5, 80);

        // --- TOYOTA ---
        add("Toyota", "Camry", "2024", "2.0 (Бензин)", "АИ-92", 7.5, 60);
        add("Toyota", "Camry", "2024", "2.5 (Бензин)", "АИ-95", 8.0, 60);
        add("Toyota", "RAV4", "2024", "2.0 (Бензин)", "АИ-92", 7.5, 55);
        add("Toyota", "RAV4", "2024", "2.5 (Бензин)", "АИ-95", 8.0, 55);
        add("Toyota", "Land Cruiser 300", "2024", "3.5 Turbo (Бензин)", "АИ-95", 12.0, 80);
        add("Toyota", "Land Cruiser 300", "2024", "3.3 Diesel (Дизель)", "ДТ", 9.5, 80);
        add("Toyota", "Land Cruiser Prado", "2024", "2.8 Diesel (Дизель)", "ДТ", 8.5, 87);
        add("Toyota", "Hilux", "2024", "2.8 Diesel (Дизель)", "ДТ", 8.5, 80);

        // --- VOLKSWAGEN ---
        add("Volkswagen", "Polo", "2022", "1.6 (Бензин)", "АИ-92", 6.5, 55);
        add("Volkswagen", "Jetta", "2023", "1.4 Turbo (Бензин)", "АИ-95", 6.5, 50);
        add("Volkswagen", "Tiguan", "2024", "1.4 Turbo (Бензин)", "АИ-95", 7.5, 58);
        add("Volkswagen", "Touareg", "2024", "3.0 Diesel (Дизель)", "ДТ", 8.0, 75);

        // --- VOLVO ---
        add("Volvo", "XC60", "2024", "2.0 Turbo (Бензин)", "АИ-95", 8.0, 71);
        add("Volvo", "XC90", "2024", "2.0 Diesel (Дизель)", "ДТ", 7.5, 71);
        add("Volvo", "S90", "2023", "2.0 Turbo (Бензин)", "АИ-95", 7.5, 60);

        // --- ОТЕЧЕСТВЕННЫЕ ---
        add("Москвич", "3", "2024", "1.5 Turbo (Бензин)", "АИ-95", 7.5, 50);
        add("Москвич", "6", "2024", "1.5 Turbo (Бензин)", "АИ-95", 7.5, 50);
        add("УАЗ", "Патриот", "2024", "2.7 (Бензин)", "АИ-92", 13.0, 68);
        add("УАЗ", "Пикап", "2024", "2.7 (Бензин)", "АИ-92", 13.5, 68);

        // СОРТИРОВКА ПО АЛФАВИТУ
        brands = new ArrayList<>(catalog.keySet());
        Collections.sort(brands, String.CASE_INSENSITIVE_ORDER);
    }

    private void add(String brand, String model, String year, String engine, String fuel, double consumption, int tank) {
        if (!catalog.containsKey(brand)) catalog.put(brand, new ArrayList<>());
        catalog.get(brand).add(new CarOption(model, year, engine, fuel, consumption, tank));
    }

    private void createScreen() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundResource(R.drawable.background);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(34), dp(24), dp(24));
        scrollView.addView(root);

        TextView title = text("ВЫБОР АВТОМОБИЛЯ", 25, true);
        title.setTextColor(ACCENT);
        title.setGravity(Gravity.CENTER);
        root.addView(title);
        space(root, 30);

        root.addView(text("Марка автомобиля", 16, true));
        space(root, 8);
        brandSpinner = spinner();
        root.addView(brandSpinner);
        space(root, 22);

        root.addView(text("Модель и двигатель", 16, true));
        space(root, 8);
        engineSpinner = spinner();
        root.addView(engineSpinner);
        space(root, 22);

        root.addView(text("Тип топлива", 16, true));
        space(root, 8);
        fuelSpinner = spinner();
        root.addView(fuelSpinner);
        space(root, 8);

        fuelInfoText = text("Выбери топливо для своего автомобиля.", 13, false);
        fuelInfoText.setTextColor(GRAY);
        root.addView(fuelInfoText);
        space(root, 24);

        LinearLayout infoCard = new LinearLayout(this);
        infoCard.setOrientation(LinearLayout.VERTICAL);
        infoCard.setPadding(dp(18), dp(18), dp(18), dp(18));
        infoCard.setBackground(roundBackground(CARD, 14));
        root.addView(infoCard);

        TextView infoTitle = text("ХАРАКТЕРИСТИКИ АВТОМОБИЛЯ", 16, true);
        infoTitle.setTextColor(ACCENT);
        infoCard.addView(infoTitle);
        space(infoCard, 18);

        engineInfoText = text("Двигатель: —", 15, false);
        infoCard.addView(engineInfoText);
        space(infoCard, 12);
        consumptionText = text("Средний расход: —", 15, false);
        infoCard.addView(consumptionText);
        space(infoCard, 12);
        tankText = text("Объём бака: —", 15, false);
        infoCard.addView(tankText);
        space(root, 20);

        TextView warning = text("Расход и объём бака указаны ориентировочно...", 13, false);
        warning.setTextColor(GRAY);
        root.addView(warning);
        space(root, 24);

        Button continueButton = button("ПРОДОЛЖИТЬ", ACCENT);
        root.addView(continueButton);
        space(root, 12);

        Button backButton = button("НАЗАД", CARD);
        root.addView(backButton);

        setContentView(scrollView);

        brandSpinner.setAdapter(adapter(brands));
        brandSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { updateEngineSpinner(position); }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        engineSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { updateSelectedCar(position); }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        continueButton.setOnClickListener(v -> continueToParameters());
        backButton.setOnClickListener(v -> finish());

        if (!brands.isEmpty()) {
            brandSpinner.setSelection(0);
            updateEngineSpinner(0);
        }
    }

    private void updateEngineSpinner(int brandPosition) {
        if (brandPosition < 0 || brandPosition >= brands.size()) return;
        String brand = brands.get(brandPosition);
        currentCars = catalog.get(brand);
        ArrayList<String> engineNames = new ArrayList<>();
        if (currentCars != null) {
            for (CarOption car : currentCars) {
                engineNames.add(car.model + " / " + car.engine + " / " + car.year);
            }
        }
        engineSpinner.setAdapter(adapter(engineNames));
        if (!engineNames.isEmpty()) {
            engineSpinner.setSelection(0);
            updateSelectedCar(0);
        }
    }

    private void updateSelectedCar(int position) {
        if (currentCars == null || position < 0 || position >= currentCars.size()) return;
        selectedCar = currentCars.get(position);

        engineInfoText.setText("Модель: " + selectedCar.model + "\nДвигатель: " + selectedCar.engine + "\nГод выпуска: " + selectedCar.year);
        consumptionText.setText("Средний расход: " + selectedCar.consumption + " л / 100 км");
        tankText.setText("Объём бака: " + selectedCar.tank + " л");

        if ("ДТ".equals(selectedCar.fuel)) {
            fuelSpinner.setAdapter(adapter(dieselFuelTypes));
            fuelSpinner.setEnabled(true);
            fuelInfoText.setText("Дизельный двигатель. Выбери сезон дизельного топлива.");
        } else if ("Гибрид".equals(selectedCar.fuel)) {
            fuelSpinner.setAdapter(adapter(hybridFuelTypes));
            fuelSpinner.setEnabled(true);
            fuelSpinner.setSelection(0);
            fuelInfoText.setText("Гибридный автомобиль. Доступны АИ-95 и АИ-100.");
        } else {
            fuelSpinner.setAdapter(adapter(gasolineFuelTypes));
            fuelSpinner.setEnabled(true);
            int recommendedPosition = 1;
            if ("АИ-92".equals(selectedCar.fuel)) recommendedPosition = 0;
            else if ("АИ-95".equals(selectedCar.fuel)) recommendedPosition = 1;
            else if ("АИ-98".equals(selectedCar.fuel)) recommendedPosition = 2;
            else if ("АИ-100".equals(selectedCar.fuel)) recommendedPosition = 3;

            fuelSpinner.setSelection(recommendedPosition);
            fuelInfoText.setText("Рекомендуемый сорт: " + selectedCar.fuel + ". Проверь требования производителя.");
        }
    }

    private void continueToParameters() {
        if (selectedCar == null) {
            Toast.makeText(this, "Сначала выбери автомобиль", Toast.LENGTH_SHORT).show();
            return;
        }
        String selectedFuel = fuelSpinner.getSelectedItem().toString();
        String brand = brandSpinner.getSelectedItem().toString();

        Intent intent = new Intent(CarActivity.this, ParametersActivity.class);
        intent.putExtra("carBrand", brand);
        intent.putExtra("carModel", selectedCar.model);
        intent.putExtra("carYear", selectedCar.year);
        intent.putExtra("carEngine", selectedCar.engine);
        intent.putExtra("carFuel", selectedFuel);
        intent.putExtra("carConsumption", selectedCar.consumption);
        intent.putExtra("carTank", selectedCar.tank);
        startActivity(intent);
    }

    private Spinner spinner() {
        Spinner spinner = new Spinner(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(58));
        spinner.setLayoutParams(params);
        spinner.setPadding(dp(12), 0, dp(12), 0);
        spinner.setBackground(roundBackground(CARD, 10));
        return spinner;
    }

    private ArrayAdapter<String> adapter(ArrayList<String> values) { return createVisibleAdapter(values); }
    private ArrayAdapter<String> adapter(String[] values) {
        ArrayList<String> list = new ArrayList<>();
        for (String value : values) list.add(value);
        return createVisibleAdapter(list);
    }

    private ArrayAdapter<String> createVisibleAdapter(ArrayList<String> values) {
        return new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, values) {
            @Override public View getView(int position, View convertView, android.view.ViewGroup parent) {
                TextView view = new TextView(CarActivity.this);
                view.setText(getItem(position));
                view.setTextColor(WHITE);
                view.setTextSize(16);
                view.setGravity(Gravity.CENTER_VERTICAL);
                view.setPadding(dp(12), 0, dp(8), 0);
                view.setSingleLine(true);
                return view;
            }
            @Override public View getDropDownView(int position, View convertView, android.view.ViewGroup parent) {
                TextView view = new TextView(CarActivity.this);
                view.setText(getItem(position));
                view.setTextColor(WHITE);
                view.setTextSize(16);
                view.setGravity(Gravity.CENTER_VERTICAL);
                view.setPadding(dp(16), dp(14), dp(12), dp(14));
                view.setBackgroundColor(CARD);
                view.setSingleLine(true);
                return view;
            }
        };
    }

    private TextView text(String value, int size, boolean bold) {
        TextView textView = new TextView(this);
        textView.setText(value);
        textView.setTextSize(size);
        textView.setTextColor(WHITE);
        if (bold) textView.setTypeface(null, Typeface.BOLD);
        return textView;
    }

    private Button button(String value, int color) {
        Button button = new Button(this);
        button.setText(value);
        button.setTextColor(WHITE);
        button.setTextSize(16);
        button.setTypeface(null, Typeface.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setAllCaps(false);
        button.setPadding(dp(12), 0, dp(12), 0);
        button.setMinHeight(dp(58));
        button.setBackground(roundBackground(color, 12));
        button.setBackgroundTintList(null);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(58));
        button.setLayoutParams(params);
        return button;
    }

    private GradientDrawable roundBackground(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private void space(LinearLayout layout, int height) {
        View view = new View(this);
        layout.addView(view, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(height)));
    }

    private int dp(int value) { return (int) (value * getResources().getDisplayMetrics().density + 0.5f); }
}