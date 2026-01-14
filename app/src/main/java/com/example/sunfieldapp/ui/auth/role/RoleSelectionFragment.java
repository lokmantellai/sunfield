package com.example.sunfieldapp.ui.auth.role;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.sunfieldapp.R;
import com.example.sunfieldapp.databinding.FragmentRoleSelectionBinding;
import com.example.sunfieldapp.utils.PrefManager;

public class RoleSelectionFragment extends Fragment {

    private FragmentRoleSelectionBinding binding;
    private PrefManager prefManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRoleSelectionBinding.inflate(inflater, container, false);
        prefManager = new PrefManager(requireContext());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.clientCard.setOnClickListener(v -> saveRoleAndNavigate("CLIENT", v));
        binding.workerCard.setOnClickListener(v -> saveRoleAndNavigate("WORKER", v));
    }

    private void saveRoleAndNavigate(String role, View view) {
        prefManager.setUserRole(role);
        Navigation.findNavController(view).navigate(R.id.action_roleSelectionFragment_to_loginFragment);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
