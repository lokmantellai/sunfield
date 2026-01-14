package com.example.sunfieldapp.ui.main.client.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.sunfieldapp.data.api.model.Profile;
import com.example.sunfieldapp.databinding.FragmentHomeBinding;
import com.example.sunfieldapp.utils.ProfileManager;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Profile profile = ProfileManager.getInstance(requireContext()).getProfile();
        if (profile != null) {
            String welcomeMessage = "Hello " + profile.getFirstname() + " " + profile.getLastname();
            binding.welcomeTextView.setText(welcomeMessage);
        } else {
            binding.welcomeTextView.setText("Hello User");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
