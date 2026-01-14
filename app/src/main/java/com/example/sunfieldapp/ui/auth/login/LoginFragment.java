package com.example.sunfieldapp.ui.auth.login;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.example.sunfieldapp.R;
import com.example.sunfieldapp.data.api.ApiService;
import com.example.sunfieldapp.data.api.RetrofitClient;
import com.example.sunfieldapp.data.api.model.LoginRequest;
import com.example.sunfieldapp.data.api.model.LoginResponse;
import com.example.sunfieldapp.data.api.model.Profile;
import com.example.sunfieldapp.databinding.FragmentLoginBinding;
import com.example.sunfieldapp.ui.main.client.ClientMainActivity;
import com.example.sunfieldapp.ui.main.worker.WorkerMainActivity;
import com.example.sunfieldapp.utils.PrefManager;
import com.example.sunfieldapp.utils.ProfileManager;
import com.example.sunfieldapp.utils.TokenManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginFragment extends Fragment {

    private FragmentLoginBinding binding;
    private PrefManager prefManager;
    private TokenManager tokenManager;
    private ProfileManager profileManager;
    private String userRole;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        prefManager = new PrefManager(requireContext());
        tokenManager = new TokenManager(requireContext());
        profileManager = ProfileManager.getInstance(requireContext());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        userRole = prefManager.getUserRole();
        NavController navController = Navigation.findNavController(view);

        binding.loginButton.setOnClickListener(v -> {
            String email = binding.emailEditText.getText().toString().trim();
            String password = binding.passwordEditText.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            performLogin(email, password);
        });

        binding.signupTextView.setOnClickListener(v -> {
            navController.navigate(R.id.action_loginFragment_to_signupFragment);
        });

        binding.forgotPasswordTextView.setOnClickListener(v -> {
            navController.navigate(R.id.action_loginFragment_to_forgotPasswordFragment);
        });
    }

    private void performLogin(String email, String password) {
        binding.loginButton.setEnabled(false);
        LoginRequest request = new LoginRequest(email, password);
        ApiService apiService = RetrofitClient.getApiService(requireContext());

        Call<LoginResponse> loginCall;
        if ("WORKER".equals(userRole)) {
            loginCall = apiService.workerLogin(request);
        } else {
            loginCall = apiService.clientLogin(request);
        }

        loginCall.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(@NonNull Call<LoginResponse> call, @NonNull Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse loginResponse = response.body();
                    tokenManager.saveToken(loginResponse.getAccessToken(), loginResponse.getTokenType());
                    fetchProfile(loginResponse.getTokenType() + " " + loginResponse.getAccessToken());
                } else {
                    binding.loginButton.setEnabled(true);
                    Toast.makeText(requireContext(), "Login failed: Invalid credentials", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<LoginResponse> call, @NonNull Throwable t) {
                binding.loginButton.setEnabled(true);
                Toast.makeText(requireContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchProfile(String authHeader) {
        ApiService apiService = RetrofitClient.getApiService(requireContext());
        
        Call<Profile> profileCall;
        if ("WORKER".equals(userRole)) {
            profileCall = apiService.getWorkerProfile(authHeader);
        } else {
            profileCall = apiService.getClientProfile(authHeader);
        }

        profileCall.enqueue(new Callback<Profile>() {
            @Override
            public void onResponse(@NonNull Call<Profile> call, @NonNull Response<Profile> response) {
                binding.loginButton.setEnabled(true);
                if (response.isSuccessful() && response.body() != null) {
                    profileManager.saveProfile(response.body());
                    if ("WORKER".equals(userRole)) {
                        navigateToWorkerMain();
                    } else {
                        navigateToClientMain();
                    }
                } else {
                    Toast.makeText(requireContext(), "Failed to load profile", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Profile> call, @NonNull Throwable t) {
                binding.loginButton.setEnabled(true);
                Toast.makeText(requireContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void navigateToClientMain() {
        Intent intent = new Intent(requireActivity(), ClientMainActivity.class);
        startActivity(intent);
        requireActivity().finish();
    }

    private void navigateToWorkerMain() {
        Intent intent = new Intent(requireActivity(), WorkerMainActivity.class);
        startActivity(intent);
        requireActivity().finish();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
