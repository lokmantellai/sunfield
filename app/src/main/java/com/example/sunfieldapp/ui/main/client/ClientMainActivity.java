package com.example.sunfieldapp.ui.main.client;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.example.sunfieldapp.R;
import com.example.sunfieldapp.data.api.ApiService;
import com.example.sunfieldapp.data.api.RetrofitClient;
import com.example.sunfieldapp.databinding.ActivityClientMainBinding;
import com.example.sunfieldapp.ui.auth.AuthActivity;
import com.example.sunfieldapp.ui.main.client.store.StoreViewModel;
import com.example.sunfieldapp.utils.ProfileManager;
import com.example.sunfieldapp.utils.TokenManager;

import java.util.HashSet;
import java.util.Set;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ClientMainActivity extends AppCompatActivity {

    private ActivityClientMainBinding binding;
    private AppBarConfiguration appBarConfiguration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityClientMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        NavController navController = navHostFragment.getNavController();

        Set<Integer> topLevelDestinations = new HashSet<>();
        topLevelDestinations.add(R.id.homeFragment);
        topLevelDestinations.add(R.id.storeFragment);
        topLevelDestinations.add(R.id.myOrdersFragment);
        topLevelDestinations.add(R.id.profileFragment);
        topLevelDestinations.add(R.id.settingsFragment);
        topLevelDestinations.add(R.id.aboutFragment);

        appBarConfiguration = new AppBarConfiguration.Builder(topLevelDestinations)
                .setOpenableLayout(binding.drawerLayout)
                .build();

        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(binding.navigationView, navController);

        // Handle Logout
        binding.navigationView.setNavigationItemSelectedListener(item -> {
            if (item.getItemId() == R.id.logoutItem) {
                performLogout(item);
                return true;
            }
            boolean handled = NavigationUI.onNavDestinationSelected(item, navController);
            if (handled) {
                binding.drawerLayout.closeDrawers();
            }
            return handled;
        });
    }

    private void performLogout(MenuItem logoutItem) {
        logoutItem.setEnabled(false);
        Toast.makeText(this, "Logging out...", Toast.LENGTH_SHORT).show();

        TokenManager tokenManager = new TokenManager(this);
        String token = "Bearer " + tokenManager.getToken();

        ApiService apiService = RetrofitClient.getApiService(this);
        apiService.clientLogout(token).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                // Whether success or failure, we clear local data
                completeLocalLogout();
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                // Continue logout locally even if network fails
                completeLocalLogout();
            }
        });
    }

    private void completeLocalLogout() {
        // Clear Token
        TokenManager tokenManager = new TokenManager(this);
        tokenManager.clearToken();

        // Clear Profile using Singleton pattern
        ProfileManager profileManager = ProfileManager.getInstance(this);
        profileManager.clearProfile();

        // Clear StoreViewModel data
        new ViewModelProvider(this).get(StoreViewModel.class).setProducts(null);

        // Navigate to AuthActivity (Login)
        Intent intent = new Intent(this, AuthActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = ((NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment)).getNavController();
        return NavigationUI.navigateUp(navController, appBarConfiguration) || super.onSupportNavigateUp();
    }
}
