package com.example.sunfieldapp.ui.main.client.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.sunfieldapp.data.api.model.Profile;
import com.example.sunfieldapp.databinding.FragmentProfileBinding;
import com.example.sunfieldapp.utils.ProfileManager;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Profile profile = ProfileManager.getInstance(requireContext()).getProfile();
        
        if (profile != null) {
            String firstName = profile.getFirstname() != null ? profile.getFirstname() : "";
            String lastName = profile.getLastname() != null ? profile.getLastname() : "";
            String fullName = (firstName + " " + lastName).trim();
            
            binding.fullNameTextView.setText(fullName.isEmpty() ? "Not set" : fullName);
            binding.emailTextView.setText(profile.getEmail() != null ? profile.getEmail() : "Not set");
            binding.countryTextView.setText(profile.getCountry() != null ? profile.getCountry() : "Not set");
        } else {
            binding.fullNameTextView.setText("Not set");
            binding.emailTextView.setText("Not set");
            binding.countryTextView.setText("Not set");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
