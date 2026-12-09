package com.example.calculatortopliva;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PointF;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;
import org.maplibre.android.MapLibre;
import org.maplibre.android.camera.CameraPosition;
import org.maplibre.android.camera.CameraUpdateFactory;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.geometry.LatLngBounds;
import org.maplibre.android.maps.MapLibreMap;
import org.maplibre.android.maps.MapView;
import org.maplibre.android.maps.Style;
import org.maplibre.android.style.layers.CircleLayer;
import org.maplibre.android.style.layers.LineLayer;
import org.maplibre.android.style.sources.GeoJsonSource;
import org.maplibre.geojson.Feature;
import org.maplibre.geojson.FeatureCollection;
import org.maplibre.geojson.LineString;
import org.maplibre.geojson.Point;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.maplibre.android.style.layers.PropertyFactory.circleColor;
import static org.maplibre.android.style.layers.PropertyFactory.circleRadius;
import static org.maplibre.android.style.layers.PropertyFactory.circleStrokeColor;
import static org.maplibre.android.style.layers.PropertyFactory.circleStrokeWidth;
import static org.maplibre.android.style.layers.PropertyFactory.lineColor;
import static org.maplibre.android.style.layers.PropertyFactory.lineOpacity;
import static org.maplibre.android.style.layers.PropertyFactory.lineWidth;

public class StationsActivity extends Activity {

    private MapView mapView;
    private MapLibreMap mapLibreMap;
    private LatLng userLocation = new LatLng(55.751244, 37.618423);
    private boolean isLightTheme = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        MapLibre.getInstance(this);
        setContentView(R.layout.activity_stations);

        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        isLightTheme = prefs.getBoolean("is_light_theme", false);

        int bgColor = isLightTheme ? Color.parseColor("#F5F7FA") : Color.parseColor("#12161D");
        getWindow().setStatusBarColor(bgColor);
        getWindow().setNavigationBarColor(bgColor);

        mapView = findViewById(R.id.mapView);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        mapView.onCreate(savedInstanceState);

        Button btnZoomIn = findViewById(R.id.btnZoomIn);
        Button btnZoomOut = findViewById(R.id.btnZoomOut);

        btnZoomIn.setOnClickListener(v -> {
            if (mapLibreMap != null) mapLibreMap.animateCamera(CameraUpdateFactory.zoomIn());
        });

        btnZoomOut.setOnClickListener(v -> {
            if (mapLibreMap != null) mapLibreMap.animateCamera(CameraUpdateFactory.zoomOut());
        });

        mapView.getMapAsync(map -> {
            mapLibreMap = map;

            map.getUiSettings().setZoomGesturesEnabled(true);
            map.getUiSettings().setScrollGesturesEnabled(true);
            map.getUiSettings().setRotateGesturesEnabled(true);
            map.getUiSettings().setDoubleTapGesturesEnabled(true);

            // ВЫБИРАЕМ СТИЛЬ КАРТЫ В ЗАВИСИМОСТИ ОТ ТЕМЫ
            String mapStyle = isLightTheme
                    ? "https://tiles.openfreemap.org/styles/liberty"
                    : "https://tiles.openfreemap.org/styles/dark";

            map.setStyle(mapStyle, style -> {
                addFuelStations(style);

                map.addOnMapClickListener(point -> {
                    PointF screenPoint = map.getProjection().toScreenLocation(point);
                    List<Feature> features = map.queryRenderedFeatures(screenPoint, "fuel-circles");

                    if (!features.isEmpty()) {
                        Feature clickedFeature = features.get(0);
                        String name = clickedFeature.getStringProperty("name");
                        if (name == null || name.isEmpty() || name.equals("АЗС (без названия)")) {
                            name = "Название неизвестно";
                        }
                        Toast.makeText(StationsActivity.this, "Маршрут до: " + name, Toast.LENGTH_SHORT).show();
                        drawRouteTo(point);
                    }
                    return true;
                });
            });

            CameraPosition position = new CameraPosition.Builder()
                    .target(userLocation)
                    .zoom(9.0)
                    .build();
            map.setCameraPosition(position);
        });
    }

    private void addFuelStations(Style style) {
        try {
            List<Feature> features = new ArrayList<>();

            Feature testMsk = Feature.fromGeometry(Point.fromLngLat(37.618423, 55.751244));
            testMsk.addStringProperty("name", "Москва (Тест)");
            features.add(testMsk);

            String json = readAsset("azs_moscow.geojson");
            FeatureCollection collection = FeatureCollection.fromJson(json);

            if (collection != null && collection.features() != null) {
                for (Feature f : collection.features()) {
                    String name = null;
                    if (f.hasNonNullValueForProperty("name")) name = f.getStringProperty("name");
                    else if (f.hasNonNullValueForProperty("brand")) name = f.getStringProperty("brand");
                    else if (f.hasNonNullValueForProperty("operator")) name = f.getStringProperty("operator");

                    if (name == null || name.trim().isEmpty()) name = "АЗС (без названия)";
                    f.addStringProperty("name", name);
                    features.add(f);
                }
            }

            GeoJsonSource source = new GeoJsonSource("fuel-source", FeatureCollection.fromFeatures(features));
            style.addSource(source);

            CircleLayer circleLayer = new CircleLayer("fuel-circles", "fuel-source")
                    .withProperties(
                            circleRadius(7f),
                            circleColor("#00AA8C"),
                            circleStrokeWidth(2f),
                            circleStrokeColor("#FFFFFF")
                    );
            style.addLayer(circleLayer);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void drawRouteTo(LatLng destination) {
        String url = "https://router.project-osrm.org/route/v1/driving/"
                + userLocation.getLongitude() + "," + userLocation.getLatitude() + ";"
                + destination.getLongitude() + "," + destination.getLatitude()
                + "?overview=full&geometries=geojson";

        new Thread(() -> {
            try {
                URL osrmUrl = new URL(url);
                HttpURLConnection conn = (HttpURLConnection) osrmUrl.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) response.append(line);
                reader.close();

                JSONObject json = new JSONObject(response.toString());
                if (!json.has("routes") || json.getJSONArray("routes").length() == 0) {
                    runOnUiThread(() -> Toast.makeText(this, "Маршрут не найден", Toast.LENGTH_SHORT).show());
                    return;
                }

                JSONArray coordinates = json.getJSONArray("routes")
                        .getJSONObject(0)
                        .getJSONObject("geometry")
                        .getJSONArray("coordinates");

                List<Point> routePoints = new ArrayList<>();
                for (int i = 0; i < coordinates.length(); i++) {
                    JSONArray coord = coordinates.getJSONArray(i);
                    routePoints.add(Point.fromLngLat(coord.getDouble(0), coord.getDouble(1)));
                }

                runOnUiThread(() -> drawRouteLine(routePoints, destination));

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Ошибка интернета", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void drawRouteLine(List<Point> routePoints, LatLng destination) {
        if (mapLibreMap == null) return;

        mapLibreMap.getStyle(style -> {
            if (style.getLayer("route-layer") != null) style.removeLayer("route-layer");
            if (style.getSource("route-source") != null) style.removeSource("route-source");

            LineString lineString = LineString.fromLngLats(routePoints);
            GeoJsonSource routeSource = new GeoJsonSource("route-source",
                    FeatureCollection.fromFeature(Feature.fromGeometry(lineString)));
            style.addSource(routeSource);

            LineLayer routeLayer = new LineLayer("route-layer", "route-source")
                    .withProperties(lineColor("#00AA8C"), lineWidth(5f), lineOpacity(0.8f));
            style.addLayer(routeLayer);

            LatLngBounds bounds = new LatLngBounds.Builder()
                    .include(userLocation)
                    .include(destination)
                    .build();
            mapLibreMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 150));
        });
    }

    private String readAsset(String name) throws Exception {
        InputStream is = getAssets().open(name);
        BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) sb.append(line);
        reader.close();
        return sb.toString();
    }

    @Override protected void onStart() { super.onStart(); mapView.onStart(); }
    @Override protected void onResume() { super.onResume(); mapView.onResume(); }
    @Override protected void onPause() { mapView.onPause(); super.onPause(); }
    @Override protected void onStop() { super.onStop(); mapView.onStop(); }
    @Override protected void onDestroy() { mapView.onDestroy(); super.onDestroy(); }
    @Override public void onLowMemory() { super.onLowMemory(); mapView.onLowMemory(); }
    @Override protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (mapView != null) mapView.onSaveInstanceState(outState);
    }
}