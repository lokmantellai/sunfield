package com.example.sunfieldapp.ui.main.worker.tasks;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import org.osmdroid.util.GeoPoint;

public class WorkerTasksViewModel extends ViewModel {
    private final MutableLiveData<Integer> selectedTab = new MutableLiveData<>();
    private final MutableLiveData<GeoPoint> focusLocation = new MutableLiveData<>();

    public void setSelectedTab(Integer index) {
        selectedTab.setValue(index);
    }

    public LiveData<Integer> getSelectedTab() {
        return selectedTab;
    }

    public void setFocusLocation(GeoPoint point) {
        focusLocation.setValue(point);
    }

    public LiveData<GeoPoint> getFocusLocation() {
        return focusLocation;
    }
}
