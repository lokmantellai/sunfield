package com.example.sunfieldapp.ui.main.client.store;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.sunfieldapp.databinding.FragmentStoreBinding;
import com.google.android.material.tabs.TabLayoutMediator;

public class StoreFragment extends Fragment {

    private FragmentStoreBinding binding;
    private StoreViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentStoreBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Shared ViewModel using Activity scope
        viewModel = new ViewModelProvider(requireActivity()).get(StoreViewModel.class);

        StorePagerAdapter storePagerAdapter = new StorePagerAdapter(this);
        binding.viewPager.setAdapter(storePagerAdapter);

        // Keep fragments in memory to prevent repeated recreation during tab switching
        binding.viewPager.setOffscreenPageLimit(1);

        new TabLayoutMediator(binding.tabLayout, binding.viewPager, (tab, position) -> {
            if (position == 1) {
                tab.setText("Map");
            } else {
                tab.setText("List");
            }
        }).attach();

        // Observe tab selection
        viewModel.getSelectedTab().observe(getViewLifecycleOwner(), tabIndex -> {
            if (tabIndex != null && binding != null) {
                // Post ensures the ViewPager is ready to receive navigation commands
                binding.viewPager.post(() -> {
                    if (binding != null) {
                        binding.viewPager.setCurrentItem(tabIndex, true);
                        viewModel.setSelectedTab(null);
                    }
                });
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
