package com.example.lostandfound;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.tasks.CancellationTokenSource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MapActivity extends Activity implements OnMapReadyCallback {
    public static final String EXTRA_FOCUS_ADVERT_ID = "focus_advert_id";
    private static final int LOCATION_PERMISSION_REQUEST = 3001;

    private DatabaseHelper databaseHelper;
    private FusedLocationProviderClient fusedLocationClient;
    private GoogleMap googleMap;
    private MapView mapView;
    private Spinner radiusSpinner;
    private TextView mapStatusText;
    private Location currentLocation;
    private long focusAdvertId = -1;
    private LinearLayout mapInfoCard;
    private TextView mapCardBadge;
    private TextView mapCardTitle;
    private TextView mapCardCategory;
    private TextView mapCardLocation;
    private TextView mapCardDate;
    private final Map<Marker, Advert> markerAdverts = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        databaseHelper = new DatabaseHelper(this);
        focusAdvertId = getIntent().getLongExtra(EXTRA_FOCUS_ADVERT_ID, -1);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        mapView = findViewById(R.id.mapView);
        radiusSpinner = findViewById(R.id.radiusSpinner);
        mapStatusText = findViewById(R.id.mapStatusText);
        mapInfoCard = findViewById(R.id.mapInfoCard);
        mapCardBadge = findViewById(R.id.mapCardBadge);
        mapCardTitle = findViewById(R.id.mapCardTitle);
        mapCardCategory = findViewById(R.id.mapCardCategory);
        mapCardLocation = findViewById(R.id.mapCardLocation);
        mapCardDate = findViewById(R.id.mapCardDate);
        Button currentLocationButton = findViewById(R.id.currentLocationButton);
        TextView backArrow = findViewById(R.id.backArrow);

        ArrayAdapter<CharSequence> radiusAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.radius_array,
                android.R.layout.simple_spinner_item
        );
        radiusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        radiusSpinner.setAdapter(radiusAdapter);

        backArrow.setOnClickListener(v -> finish());
        currentLocationButton.setOnClickListener(v -> getCurrentLocation());
        radiusSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                addAdvertMarkers();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                addAdvertMarkers();
            }
        });

        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap map) {
        googleMap = map;
        googleMap.getUiSettings().setZoomControlsEnabled(true);
        googleMap.setOnMarkerClickListener(marker -> {
            Advert advert = markerAdverts.get(marker);
            if (advert != null) {
                showAdvertCard(advert);
            }
            marker.showInfoWindow();
            return false;
        });
        LatLng melbourne = new LatLng(-37.8136, 144.9631);
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(melbourne, 10f));
        addAdvertMarkers();
    }

    private void getCurrentLocation() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_PERMISSION_REQUEST
            );
            return;
        }

        if (googleMap != null) {
            googleMap.setMyLocationEnabled(true);
        }

        CancellationTokenSource tokenSource = new CancellationTokenSource();
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, tokenSource.getToken())
                .addOnSuccessListener(this, location -> {
                    if (location == null) {
                        mapStatusText.setText("Current location not available. Showing all adverts.");
                        addAdvertMarkers();
                        return;
                    }
                    currentLocation = location;
                    LatLng userLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                    if (googleMap != null && getSelectedRadiusKm() > 0) {
                        googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 13f));
                    }
                    addAdvertMarkers();
                })
                .addOnFailureListener(this, e -> {
                    mapStatusText.setText("Current location not available. Showing all adverts.");
                    addAdvertMarkers();
                });
    }

    private void addAdvertMarkers() {
        if (googleMap == null) {
            return;
        }

        googleMap.clear();
        markerAdverts.clear();
        mapInfoCard.setVisibility(android.view.View.GONE);
        List<Advert> adverts = databaseHelper.getAdverts("All");
        List<Advert> visibleAdverts = new ArrayList<>();
        int shownCount = 0;
        double radiusKm = getSelectedRadiusKm();

        for (Advert advert : adverts) {
            if (focusAdvertId > 0 && advert.id != focusAdvertId) {
                continue;
            }

            if (currentLocation != null && radiusKm > 0 && !isWithinRadius(advert, radiusKm)) {
                continue;
            }

            LatLng position = new LatLng(advert.latitude, advert.longitude);
            float markerColor = "Found".equals(advert.postType)
                    ? BitmapDescriptorFactory.HUE_GREEN
                    : BitmapDescriptorFactory.HUE_ORANGE;

            Marker marker = googleMap.addMarker(new MarkerOptions()
                    .position(position)
                    .title(advert.name)
                    .snippet(advert.postType + " • " + advert.category + " • " + advert.location)
                    .icon(BitmapDescriptorFactory.defaultMarker(markerColor)));
            if (marker != null) {
                markerAdverts.put(marker, advert);
            }
            visibleAdverts.add(advert);
            shownCount++;
        }

        moveCameraToVisibleAdverts(visibleAdverts);

        if (focusAdvertId > 0) {
            mapStatusText.setText(String.format(Locale.getDefault(), "Showing selected advert on map."));
        } else if (radiusKm > 0 && currentLocation == null) {
            mapStatusText.setText(String.format(Locale.getDefault(), "Tap My Location to apply %.0f km radius. Showing all adverts.", radiusKm));
        } else if (currentLocation == null || radiusKm < 0) {
            mapStatusText.setText(String.format(Locale.getDefault(), "Showing %d advert(s) on map.", shownCount));
        } else {
            mapStatusText.setText(String.format(Locale.getDefault(), "Showing %d advert(s) within %.0f km.", shownCount, radiusKm));
        }
    }

    private void moveCameraToVisibleAdverts(List<Advert> visibleAdverts) {
        if (googleMap == null || visibleAdverts.isEmpty()) {
            return;
        }

        if (visibleAdverts.size() == 1) {
            Advert advert = visibleAdverts.get(0);
            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(
                    new LatLng(advert.latitude, advert.longitude),
                    14f
            ));
            return;
        }

        LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();
        for (Advert advert : visibleAdverts) {
            boundsBuilder.include(new LatLng(advert.latitude, advert.longitude));
        }
        googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(boundsBuilder.build(), 90));
    }

    private double getSelectedRadiusKm() {
        String selected = (String) radiusSpinner.getSelectedItem();
        if ("All distances".equals(selected)) {
            return -1;
        }
        return Double.parseDouble(selected.replace(" km", ""));
    }

    private boolean isWithinRadius(Advert advert, double radiusKm) {
        float[] results = new float[1];
        Location.distanceBetween(
                currentLocation.getLatitude(),
                currentLocation.getLongitude(),
                advert.latitude,
                advert.longitude,
                results
        );
        return results[0] <= radiusKm * 1000;
    }

    private void showAdvertCard(Advert advert) {
        mapCardBadge.setText(advert.postType.toUpperCase());
        mapCardBadge.setBackgroundResource("Found".equals(advert.postType) ? R.drawable.badge_found : R.drawable.badge_lost);
        mapCardTitle.setText(advert.name);
        mapCardCategory.setText(advert.category);
        mapCardLocation.setText(advert.location);
        mapCardDate.setText(advert.postedAt);
        mapInfoCard.setVisibility(android.view.View.VISIBLE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation();
            } else {
                Toast.makeText(this, "Location permission is needed for radius search.", Toast.LENGTH_SHORT).show();
                addAdvertMarkers();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
        addAdvertMarkers();
    }

    @Override
    protected void onPause() {
        mapView.onPause();
        super.onPause();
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
}
