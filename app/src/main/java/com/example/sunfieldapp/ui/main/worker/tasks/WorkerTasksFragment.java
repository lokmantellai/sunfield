package com.example.sunfieldapp.ui.main.worker.tasks;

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
import androidx.navigation.Navigation;

import com.example.sunfieldapp.R;
import com.example.sunfieldapp.data.api.OsrmService;
import com.example.sunfieldapp.data.api.RetrofitClient;
import com.example.sunfieldapp.data.api.WorkerTaskService;
import com.example.sunfieldapp.data.api.model.OsrmResponse;
import com.example.sunfieldapp.data.api.model.WorkerTask;
import com.example.sunfieldapp.databinding.FragmentWorkerTasksBinding;
import com.example.sunfieldapp.utils.ProfileManager;
import com.example.sunfieldapp.utils.TokenManager;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;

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

public class WorkerTasksFragment extends Fragment {

    private FragmentWorkerTasksBinding binding;
    private WorkerTaskAdapter adapter;
    private WorkerTasksViewModel viewModel;
    private MyLocationNewOverlay myLocationOverlay;
    private Polyline currentRoutePolyline;
    private OsrmService osrmService;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    initLocationOverlay();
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
        binding = FragmentWorkerTasksBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(WorkerTasksViewModel.class);

        setupTabLayout();
        setupRecyclerView();
        initMap();
        checkLocationPermission();
        fetchTasks();
        setupObservers();
    }

    private void setupTabLayout() {
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("List"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Map"));

        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    binding.containerList.setVisibility(View.VISIBLE);
                    binding.containerMap.setVisibility(View.GONE);
                } else {
                    binding.containerList.setVisibility(View.GONE);
                    binding.containerMap.setVisibility(View.VISIBLE);
                }
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupRecyclerView() {
        adapter = new WorkerTaskAdapter(taskId -> {
            WorkerTask selectedTask = null;
            for (WorkerTask t : adapter.getTasks()) {
                if (t.getTaskId() == taskId) {
                    selectedTask = t;
                    break;
                }
            }
            if (selectedTask != null) {
                Bundle args = new Bundle();
                args.putString("task_json", new Gson().toJson(selectedTask));
                Navigation.findNavController(requireView()).navigate(R.id.action_workerTasksFragment_to_taskDetailFragment, args);
            }
        });
        binding.rvTasks.setAdapter(adapter);
    }

    private void initMap() {
        binding.mapView.setMultiTouchControls(true);
        binding.mapView.setTileSource(TileSourceFactory.MAPNIK);
        binding.mapView.getZoomController().setVisibility(org.osmdroid.views.CustomZoomButtonsController.Visibility.ALWAYS);
        binding.mapView.getZoomController().getDisplay().setPositions(false, CustomZoomButtonsDisplay.HorizontalPosition.RIGHT, CustomZoomButtonsDisplay.VerticalPosition.CENTER);
        
        binding.mapView.getController().setZoom(12.0);
        binding.mapView.getController().setCenter(new GeoPoint(28.0339, 1.6596));

        binding.btnMyLocation.setOnClickListener(v -> {
            if (myLocationOverlay != null && myLocationOverlay.getMyLocation() != null) {
                binding.mapView.getController().animateTo(myLocationOverlay.getMyLocation());
                binding.mapView.getController().setZoom(15.0);
            }
        });
    }

    private void setupObservers() {
        viewModel.getSelectedTab().observe(getViewLifecycleOwner(), index -> {
            if (index != null) {
                binding.tabLayout.getTabAt(index).select();
                viewModel.setSelectedTab(null);
            }
        });

        viewModel.getFocusLocation().observe(getViewLifecycleOwner(), point -> {
            if (point != null) {
                binding.mapView.postDelayed(() -> {
                    binding.mapView.getController().setZoom(16.0);
                    binding.mapView.getController().animateTo(point);
                    calculateRoute(point);
                    viewModel.setFocusLocation(null);
                }, 500);
            }
        });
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

    private void fetchTasks() {
        binding.progressBar.setVisibility(View.VISIBLE);
        int workerId = ProfileManager.getInstance(requireContext()).getProfile().getWorkerId();
        String token = "Bearer " + new TokenManager(requireContext()).getToken();

        WorkerTaskService service = RetrofitClient.getWorkerTaskService(requireContext());
        service.getWorkerTasks(token, workerId).enqueue(new Callback<List<WorkerTask>>() {
            @Override
            public void onResponse(@NonNull Call<List<WorkerTask>> call, @NonNull Response<List<WorkerTask>> response) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    List<WorkerTask> tasks = response.body();
                    adapter.setTasks(tasks);
                    updateMapWithTasks(tasks);
                    binding.tvEmptyState.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
                }
            }
            @Override public void onFailure(@NonNull Call<List<WorkerTask>> call, @NonNull Throwable t) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);
            }
        });
    }

    private void updateMapWithTasks(List<WorkerTask> tasks) {
        if (binding == null) return;
        binding.mapView.getOverlays().removeIf(o -> o instanceof Marker);

        for (WorkerTask task : tasks) {
            if (task.getLatitude() != 0.0 && task.getLongitude() != 0.0) {
                GeoPoint point = new GeoPoint(task.getLatitude(), task.getLongitude());
                Marker marker = new Marker(binding.mapView);
                marker.setPosition(point);
                marker.setTitle(task.getDescription());
                marker.setSnippet("Client: " + task.getClientFirstname() + " " + task.getClientLastname());
                marker.setOnMarkerClickListener((m, mv) -> {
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
            Toast.makeText(requireContext(), "Waiting for location...", Toast.LENGTH_SHORT).show();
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
                }
            }
            @Override public void onFailure(@NonNull Call<OsrmResponse> call, @NonNull Throwable t) {}
        });
    }

    private void drawRoute(OsrmResponse.Route route, GeoPoint start, GeoPoint end) {
        if (binding == null) return;
        if (currentRoutePolyline != null) binding.mapView.getOverlays().remove(currentRoutePolyline);

        List<GeoPoint> routePoints = new ArrayList<>();
        for (List<Double> coord : route.geometry.coordinates) {
            routePoints.add(new GeoPoint(coord.get(1), coord.get(0)));
        }

        currentRoutePolyline = new Polyline();
        currentRoutePolyline.setPoints(routePoints);
        currentRoutePolyline.setColor(Color.BLUE);
        currentRoutePolyline.setWidth(8f);
        binding.mapView.getOverlays().add(currentRoutePolyline);

        binding.routeInfoCard.setVisibility(View.VISIBLE);
        binding.tvDistance.setText(String.format(Locale.getDefault(), "Distance: %.1f km", route.distance / 1000.0));
        binding.tvDuration.setText(String.format(Locale.getDefault(), "Estimated time: %.0f min", route.duration / 60.0));

        List<GeoPoint> points = new ArrayList<>();
        points.add(start); points.add(end);
        binding.mapView.zoomToBoundingBox(BoundingBox.fromGeoPoints(points), true, 100);
        binding.mapView.invalidate();
    }

    @Override public void onResume() { super.onResume(); if (binding != null) binding.mapView.onResume(); }
    @Override public void onPause() { super.onPause(); if (binding != null) binding.mapView.onPause(); }
    @Override public void onDestroyView() { 
        if (binding != null) { binding.mapView.onPause(); binding.mapView.getOverlays().clear(); }
        super.onDestroyView(); binding = null; 
    }
}
