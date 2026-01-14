package com.example.sunfieldapp.ui.main.client.store;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.sunfieldapp.ui.main.client.store.list.StoreListFragment;
import com.example.sunfieldapp.ui.main.client.store.map.StoreMapFragment;

public class StorePagerAdapter extends FragmentStateAdapter {

    public StorePagerAdapter(@NonNull Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position == 1) {
            return new StoreMapFragment();
        }
        return new StoreListFragment();
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}
