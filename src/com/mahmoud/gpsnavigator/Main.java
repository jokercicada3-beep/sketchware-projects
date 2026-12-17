package com.mahmoud.gpsnavigator;

import android.app.Activity;
import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Main extends Activity implements OnMapReadyCallback, GoogleMap.OnMyLocationButtonClickListener, GoogleMap.OnMyLocationClickListener {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private static final String DIRECTIONS_API_KEY = "YOUR_DIRECTIONS_API_KEY";
    private static final String MAPS_API_KEY = "YOUR_GOOGLE_MAPS_API_KEY";

    private MapView mapView;
    private GoogleMap gMap;
    private FusedLocationProviderClient fusedLocationClient;
    private EditText searchEditText;
    private Button locateButton;
    private Button routeButton;
    private LatLng currentLocation;
    private LatLng destinationLocation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        RelativeLayout layout = new RelativeLayout(this);
        layout.setLayoutParams(new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.MATCH_PARENT));

        mapView = new MapView(this);
        mapView.setId(1001);
        RelativeLayout.LayoutParams mapParams = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.MATCH_PARENT);
        layout.addView(mapView, mapParams);

        searchEditText = new EditText(this);
        searchEditText.setId(1002);
        searchEditText.setHint("ابحث عن عنوان...");
        searchEditText.setPadding(16, 16, 16, 16);
        searchEditText.setBackgroundColor(0xFFFFFFFF);
        RelativeLayout.LayoutParams searchParams = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT);
        searchParams.setMargins(16, 16, 16, 0);
        searchParams.addRule(RelativeLayout.ALIGN_PARENT_TOP);
        layout.addView(searchEditText, searchParams);

        locateButton = new Button(this);
        locateButton.setId(1003);
        locateButton.setText("موقعي");
        RelativeLayout.LayoutParams locateParams = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT);
        locateParams.setMargins(16, 80, 16, 0);
        locateParams.addRule(RelativeLayout.ALIGN_PARENT_TOP);
        locateParams.addRule(RelativeLayout.ALIGN_PARENT_END);
        layout.addView(locateButton, locateParams);

        routeButton = new Button(this);
        routeButton.setId(1004);
        routeButton.setText("أسرع طريق إلى الوجهة");
        RelativeLayout.LayoutParams routeParams = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT);
        routeParams.setMargins(16, 16, 16, 16);
        routeParams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        routeParams.addRule(RelativeLayout.CENTER_HORIZONTAL);
        layout.addView(routeButton, routeParams);

        setContentView(layout);

        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        locateButton.setOnClickListener(v -> requestMyLocation());

        routeButton.setOnClickListener(v -> {
            String query = searchEditText.getText().toString().trim();
            if (query.isEmpty()) {
                Toast.makeText(this, "الرجاء إدخال عنوان", Toast.LENGTH_SHORT).show();
                return;
            }
            if (currentLocation == null) {
                Toast.makeText(this, "الرجاء تحديد موقعك الحالي أولاً", Toast.LENGTH_SHORT).show();
                return;
            }
            new GeocodeTask().execute(query);
        });
    }

    private void requestMyLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }
        if (gMap != null) {
            gMap.setMyLocationEnabled(true);
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                currentLocation = new LatLng(location.getLatitude(), location.getLongitude());
                if (gMap != null) {
                    gMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 15f));
                    gMap.addMarker(new MarkerOptions().position(currentLocation).title("موقعي الحالي"));
                }
            } else {
                Toast.makeText(this, "تعذر جلب الموقع الحالي", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        gMap = googleMap;
        gMap.setOnMyLocationButtonClickListener(this);
        gMap.setOnMyLocationClickListener(this);
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            gMap.setMyLocationEnabled(true);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            requestMyLocation();
        }
    }

    @Override
    public boolean onMyLocationButtonClick() {
        requestMyLocation();
        return true;
    }

    @Override
    public void onMyLocationClick(@NonNull Location location) {
        currentLocation = new LatLng(location.getLatitude(), location.getLongitude());
        if (gMap != null) {
            gMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 15f));
        }
    }

    private class GeocodeTask extends AsyncTask<String, Void, LatLng> {
        @Override
        protected LatLng doInBackground(String... params) {
            try {
                Geocoder geocoder = new Geocoder(Main.this, Locale.getDefault());
                List<Address> addresses = geocoder.getFromLocationName(params[0], 1);
                if (addresses != null && !addresses.isEmpty()) {
                    Address addr = addresses.get(0);
                    return new LatLng(addr.getLatitude(), addr.getLongitude());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(LatLng latLng) {
            if (latLng != null) {
                destinationLocation = latLng;
                if (gMap != null) {
                    gMap.clear();
                    gMap.addMarker(new MarkerOptions().position(currentLocation).title("موقعي الحالي"));
                    gMap.addMarker(new MarkerOptions().position(destinationLocation).title("الوجهة"));
                    gMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 12f));
                }
                new FetchRouteTask().execute();
            } else {
                Toast.makeText(Main.this, "لم يتم العثور على العنوان", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private class FetchRouteTask extends AsyncTask<Void, Void, String> {
        @Override
        protected String doInBackground(Void... voids) {
            try {
                String origin = currentLocation.latitude + "," + currentLocation.longitude;
                String dest = destinationLocation.latitude + "," + destinationLocation.longitude;
                String urlStr = "https://maps.googleapis.com/maps/api/directions/json?" +
                        "origin=" + URLEncoder.encode(origin, "UTF-8") +
                        "&destination=" + URLEncoder.encode(dest, "UTF-8") +
                        "&mode=driving" +
                        "&alternatives=true" +
                        "&key=" + DIRECTIONS_API_KEY;
                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                reader.close();
                return sb.toString();
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(String json) {
            if (json == null) {
                Toast.makeText(Main.this, "فشل في جلب المسار", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                JSONObject root = new JSONObject(json);
                JSONArray routes = root.getJSONArray("routes");
                if (routes.length() == 0) {
                    Toast.makeText(Main.this, "لا يوجد مسار متاح", Toast.LENGTH_SHORT).show();
                    return;
                }
                JSONObject bestRoute = null;
                long minDuration = Long.MAX_VALUE;
                for (int i = 0; i < routes.length(); i++) {
                    JSONObject route = routes.getJSONObject(i);
                    JSONArray legs = route.getJSONArray("legs");
                    JSONObject leg = legs.getJSONObject(0);
                    JSONObject duration = leg.getJSONObject("duration");
                    long val = duration.getLong("value");
                    if (val < minDuration) {
                        minDuration = val;
                        bestRoute = route;
                    }
                }
                if (bestRoute == null) bestRoute = routes.getJSONObject(0);
                JSONArray legs = bestRoute.getJSONArray("legs");
                JSONObject leg = legs.getJSONObject(0);
                String startAddress = leg.getString("start_address");
                String endAddress = leg.getString("end_address");
                String distance = leg.getJSONObject("distance").getString("text");
                String duration = leg.getJSONObject("duration").getString("text");

                JSONArray steps = leg.getJSONArray("steps");
                List<LatLng> points = new ArrayList<>();
                points.add(currentLocation);
                for (int i = 0; i < steps.length(); i++) {
                    JSONObject step = steps.getJSONObject(i);
                    JSONObject start = step.getJSONObject("start_location");
                    points.add(new LatLng(start.getDouble("lat"), start.getDouble("lng")));
                    JSONObject end = step.getJSONObject("end_location");
                    points.add(new LatLng(end.getDouble("lat"), end.getDouble("lng")));
                }
                points.add(destinationLocation);

                if (gMap != null) {
                    gMap.clear();
                    gMap.addMarker(new MarkerOptions().position(currentLocation).title("البداية: " + startAddress));
                    gMap.addMarker(new MarkerOptions().position(destinationLocation).title("الوجهة: " + endAddress));
                    PolylineOptions line = new PolylineOptions();
                    line.addAll(points);
                    line.width(10);
                    line.color(0xFF0066FF);
                    gMap.addPolyline(line);
                    gMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 12f));
                }

                Toast.makeText(Main.this, "المسار الأسرع: " + distance + " - المدة: " + duration, Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(Main.this, "خطأ في تحليل المسار", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mapView.onDestroy();
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        mapView.onLowMemory();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        mapView.onSaveInstanceState(outState);
    }
}