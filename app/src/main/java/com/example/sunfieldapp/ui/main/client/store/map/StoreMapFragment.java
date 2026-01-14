package com.example.sunfieldapp.ui.main.client.store.map;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.sunfieldapp.data.api.OsrmService;
import com.example.sunfieldapp.data.api.model.OsrmResponse;
import com.example.sunfieldapp.data.api.model.Product;
import com.example.sunfieldapp.databinding.FragmentStoreMapBinding;
import com.example.sunfieldapp.ui.main.client.store.StoreViewModel;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.CustomZoomButtonsDisplay;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class StoreMapFragment extends Fragment {

    private FragmentStoreMapBinding binding;
    private StoreViewModel viewModel;
    private MyLocationNewOverlay myLocationOverlay;
    private Polyline currentRoutePolyline;
    private OsrmService osrmService;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    initLocationOverlay();
                } else {
                    Toast.makeText(requireContext(), "Location permission required", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Configuration.getInstance().load(requireContext(), PreferenceManager.getDefaultSharedPreferences(requireContext()));
        Configuration.getInstance().setUserAgentValue(requireContext().getPackageName());

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://router.project-osrm.org/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        osrmService = retrofit.create(OsrmService.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentStoreMapBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initMap();
        checkLocationPermission();
        setupViewModel();
        setupFab();
    }

    private void initMap() {
        binding.mapView.setMultiTouchControls(true);
        binding.mapView.setTileSource(TileSourceFactory.MAPNIK);
        binding.mapView.getZoomController().setVisibility(org.osmdroid.views.CustomZoomButtonsController.Visibility.ALWAYS);
        binding.mapView.getZoomController().getDisplay().setPositions(false, CustomZoomButtonsDisplay.HorizontalPosition.RIGHT, CustomZoomButtonsDisplay.VerticalPosition.CENTER);
        
        binding.mapView.getController().setZoom(12.0);
        GeoPoint startPoint = new GeoPoint(28.0339, 1.6596);
        binding.mapView.getController().setCenter(startPoint);
    }

    private void checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            initLocationOverlay();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    private void initLocationOverlay() {
        if (binding == null) return;
        myLocationOverlay = new MyLocationNewOverlay(new GpsMyLocationProvider(requireContext()), binding.mapView);
        myLocationOverlay.enableMyLocation();
        binding.mapView.getOverlays().add(myLocationOverlay);
    }

    private void setupFab() {
        binding.btnMyLocation.setOnClickListener(v -> {
            if (myLocationOverlay != null && myLocationOverlay.getMyLocation() != null) {
                binding.mapView.getController().animateTo(myLocationOverlay.getMyLocation());
                binding.mapView.getController().setZoom(15.0);
            }
        });
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(requireActivity()).get(StoreViewModel.class);
        viewModel.getProducts().observe(getViewLifecycleOwner(), this::updateMapWithProducts);
        
        viewModel.getSelectedLocation().observe(getViewLifecycleOwner(), location -> {
            if (location != null && binding != null) {
                binding.mapView.postDelayed(() -> {
                    if (binding != null) {
                        binding.mapView.getController().setZoom(16.0);
                        binding.mapView.getController().animateTo(location);
                        viewModel.setSelectedLocation(null);
                    }
                }, 200);
            }
        });
    }

    private void updateMapWithProducts(List<Product> products) {
        if (products == null || binding == null) return;

        // Keep MyLocationOverlay and Route Polyline
        binding.mapView.getOverlays().removeIf(overlay -> overlay instanceof Marker);

        for (Product product : products) {
            if (product.getSellerLatitude() != 0.0 && product.getSellerLongitude() != 0.0) {
                GeoPoint point = new GeoPoint(product.getSellerLatitude(), product.getSellerLongitude());
                Marker marker = new Marker(binding.mapView);
                marker.setPosition(point);
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                marker.setTitle(product.getName());
                marker.setSubDescription(product.getSellerFirstname() + " " + product.getSellerLastname() + "\n" + product.getSellerPhoneNumber());
                
                marker.setOnMarkerClickListener((m, mapView) -> {
                    calculateRoute(point);
                    m.showInfoWindow();
                    return true;
                });

                binding.mapView.getOverlays().add(marker);
            }
        }
        binding.mapView.invalidate();
    }

    private void calculateRoute(GeoPoint destination) {
        GeoPoint userLocation = (myLocationOverlay != null) ? myLocationOverlay.getMyLocation() : null;

        if (userLocation == null) {
            Toast.makeText(requireContext(), "Waiting for your location...", Toast.LENGTH_SHORT).show();
            return;
        }

        String coords = String.format(Locale.US, "%f,%f;%f,%f", 
                userLocation.getLongitude(), userLocation.getLatitude(),
                destination.getLongitude(), destination.getLatitude());

        osrmService.getRoute(coords, "full", "geojson").enqueue(new Callback<OsrmResponse>() {
            @Override
            public void onResponse(@NonNull Call<OsrmResponse> call, @NonNull Response<OsrmResponse> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().routes.isEmpty()) {
                    drawRoute(response.body().routes.get(0), userLocation, destination);
                } else {
                    Toast.makeText(requireContext(), "Failed to calculate route", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<OsrmResponse> call, @NonNull Throwable t) {
                Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void drawRoute(OsrmResponse.Route route, GeoPoint start, GeoPoint end) {
        if (binding == null) return;

        // Remove old route
        if (currentRoutePolyline != null) {
            binding.mapView.getOverlays().remove(currentRoutePolyline);
        }

        // Convert coordinates to GeoPoints
        List<GeoPoint> routePoints = new ArrayList<>();
        for (List<Double> coord : route.geometry.coordinates) {
            routePoints.add(new GeoPoint(coord.get(1), coord.get(0)));
        }

        // Create and add new Polyline
        currentRoutePolyline = new Polyline();
        currentRoutePolyline.setPoints(routePoints);
        currentRoutePolyline.setColor(Color.BLUE);
        currentRoutePolyline.setWidth(8f);
        binding.mapView.getOverlays().add(currentRoutePolyline);

        // Update UI Info
        double distanceKm = route.distance / 1000.0;
        double durationMin = route.duration / 60.0;

        binding.routeInfoCard.setVisibility(View.VISIBLE);
        binding.tvDistance.setText(String.format(Locale.getDefault(), "Distance: %.1f km", distanceKm));
        binding.tvDuration.setText(String.format(Locale.getDefault(), "Estimated time: %.0f min", durationMin));

        // Zoom to fit both points
        zoomToFit(start, end);

        binding.mapView.invalidate();
    }

    private void zoomToFit(GeoPoint p1, GeoPoint p2) {
        List<GeoPoint> points = new ArrayList<>();
        points.add(p1);
        points.add(p2);
        BoundingBox boundingBox = BoundingBox.fromGeoPoints(points);
        binding.mapView.zoomToBoundingBox(boundingBox, true, 100);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) binding.mapView.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (binding != null) binding.mapView.onPause();
    }

    @Override
    public void onDestroyView() {
        if (binding != null) {
            binding.mapView.onPause();
            binding.mapView.getOverlays().clear();
        }
        super.onDestroyView();
        binding = null;
    }
}
