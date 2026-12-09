package com.example.calculatortopliva;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Toast;

import org.maplibre.android.MapLibre;
import org.maplibre.android.camera.CameraPosition;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.maps.MapView;
import org.maplibre.android.maps.MapLibreMap;

public class StationsActivity extends Activity {

    private MapView mapView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Инициализация MapLibre до создания карты
        MapLibre.getInstance(this);

        setContentView(R.layout.activity_stations);

        mapView = findViewById(R.id.mapView);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        mapView.onCreate(savedInstanceState);

        mapView.getMapAsync(map -> {
            // Стиль карты OpenFreeMap
            map.setStyle(
                    "https://tiles.openfreemap.org/styles/liberty"
            );

            // Центрируем карту на Москве
            CameraPosition position = new CameraPosition.Builder()
                    .target(new LatLng(55.751244, 37.618423))
                    .zoom(9.0)
                    .build();

            map.setCameraPosition(position);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        mapView.onStart();
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        mapView.onPause();
        super.onPause();
    }

    @Override
    protected void onStop() {
        mapView.onStop();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        mapView.onDestroy();
        super.onDestroy();
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        mapView.onLowMemory();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);

        if (mapView != null) {
            mapView.onSaveInstanceState(outState);
        }
    }
}

