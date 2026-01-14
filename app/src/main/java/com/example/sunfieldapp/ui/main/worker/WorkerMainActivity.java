package com.example.sunfieldapp.ui.main.worker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.example.sunfieldapp.R;
import com.example.sunfieldapp.data.api.ApiService;
import com.example.sunfieldapp.data.api.RetrofitClient;
import com.example.sunfieldapp.databinding.ActivityWorkerMainBinding;
import com.example.sunfieldapp.ui.auth.AuthActivity;
import com.example.sunfieldapp.utils.PrefManager;
import com.example.sunfieldapp.utils.ProfileManager;
import com.example.sunfieldapp.utils.TokenManager;

import java.util.HashSet;
import java.util.Set;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WorkerMainActivity extends AppCompatActivity {

    private ActivityWorkerMainBinding binding;
    private AppBarConfiguration appBarConfiguration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWorkerMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        NavController navController = navHostFragment.getNavController();

        Set<Integer> topLevelDestinations = new HashSet<>();
        topLevelDestinations.add(R.id.workerHomeFragment);
        topLevelDestinations.add(R.id.workerTasksFragment);
        topLevelDestinations.add(R.id.workerProfileFragment);
        topLevelDestinations.add(R.id.workerSettingsFragment);
        topLevelDestinations.add(R.id.workerAboutFragment);

        appBarConfiguration = new AppBarConfiguration.Builder(topLevelDestinations)
                .setOpenableLayout(binding.drawerLayout)
                .build();

        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(binding.navigationView, navController);

        binding.navigationView.setNavigationItemSelectedListener(item -> {
            if (item.getItemId() == R.id.logoutItem) {
                performWorkerLogout();
                return true;
            }
            boolean handled = NavigationUI.onNavDestinationSelected(item, navController);
            if (handled) {
                binding.drawerLayout.closeDrawers();
            }
            return handled;
        });
    }

    private void performWorkerLogout() {
        Toast.makeText(this, "Logging out...", Toast.LENGTH_SHORT).show();
        
        TokenManager tokenManager = new TokenManager(this);
        String token = "Bearer " + tokenManager.getToken();

        ApiService apiService = RetrofitClient.getApiService(this);
        apiService.workerLogout(token).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                completeLocalLogout();
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                completeLocalLogout();
            }
        });
    }

    private void completeLocalLogout() {
        new TokenManager(this).clearToken();
        ProfileManager.getInstance(this).clearProfile();
        
        PrefManager prefManager = new PrefManager(this);
        prefManager.setUserRole(""); // Clear role using an empty string

        Intent intent = new Intent(this, AuthActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finishAffinity();
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = ((NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment)).getNavController();
        return NavigationUI.navigateUp(navController, appBarConfiguration) || super.onSupportNavigateUp();
    }
}
