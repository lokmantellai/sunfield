package com.example.sunfieldapp.ui.main.client.tasks;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.sunfieldapp.R;
import com.example.sunfieldapp.data.api.ApiService;
import com.example.sunfieldapp.data.api.RetrofitClient;
import com.example.sunfieldapp.data.api.model.Profile;
import com.example.sunfieldapp.data.api.model.Task;
import com.example.sunfieldapp.databinding.FragmentTasksBinding;
import com.example.sunfieldapp.utils.ProfileManager;
import com.example.sunfieldapp.utils.TokenManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TasksFragment extends Fragment {

    private FragmentTasksBinding binding;
    private TaskAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentTasksBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new TaskAdapter();
        binding.rvTasks.setAdapter(adapter);

        binding.fabCreateTask.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_nav_tasks_to_createTaskFragment);
        });

        loadTasks();
    }

    private void loadTasks() {
        // First load from cached profile
        Profile profile = ProfileManager.getInstance(requireContext()).getProfile();
        if (profile != null && profile.getTasks() != null) {
            updateUI(profile.getTasks());
        }
        
        // Refresh tasks from server
        refreshProfile();
    }

    private void refreshProfile() {
        TokenManager tokenManager = new TokenManager(requireContext());
        String token = "Bearer " + tokenManager.getToken();
        
        ApiService apiService = RetrofitClient.getApiService(requireContext());
        apiService.getClientProfile(token).enqueue(new Callback<Profile>() {
            @Override
            public void onResponse(@NonNull Call<Profile> call, @NonNull Response<Profile> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Profile updatedProfile = response.body();
                    ProfileManager.getInstance(requireContext()).saveProfile(updatedProfile);
                    updateUI(updatedProfile.getTasks());
                }
            }

            @Override
            public void onFailure(@NonNull Call<Profile> call, @NonNull Throwable t) {
                // Ignore failure, we still have the cached data
            }
        });
    }

    private void updateUI(List<Task> tasks) {
        if (binding == null) return;
        if (tasks != null && !tasks.isEmpty()) {
            adapter.setTasks(tasks);
            binding.rvTasks.setVisibility(View.VISIBLE);
            binding.tvEmptyState.setVisibility(View.GONE);
        } else {
            binding.rvTasks.setVisibility(View.GONE);
            binding.tvEmptyState.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
