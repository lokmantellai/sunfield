package com.example.sunfieldapp.ui.main.client.store;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sunfieldapp.data.api.model.Product;

import org.osmdroid.util.GeoPoint;

import java.util.List;

public class StoreViewModel extends ViewModel {
    private final MutableLiveData<List<Product>> products = new MutableLiveData<>();
    private final MutableLiveData<Product> selectedProduct = new MutableLiveData<>();
    private final MutableLiveData<Integer> selectedTab = new MutableLiveData<>();
    private final MutableLiveData<GeoPoint> selectedLocation = new MutableLiveData<>();

    public void setProducts(List<Product> productList) {
        products.setValue(productList);
    }

    public LiveData<List<Product>> getProducts() {
        return products;
    }

    public void setSelectedProduct(Product product) {
        selectedProduct.setValue(product);
        if (product != null) {
            setSelectedLocation(new GeoPoint(product.getSellerLatitude(), product.getSellerLongitude()));
        }
    }

    public LiveData<Product> getSelectedProduct() {
        return selectedProduct;
    }

    public void setSelectedTab(Integer tabIndex) {
        selectedTab.setValue(tabIndex);
    }

    public LiveData<Integer> getSelectedTab() {
        return selectedTab;
    }

    public void setSelectedLocation(GeoPoint location) {
        selectedLocation.setValue(location);
    }

    public LiveData<GeoPoint> getSelectedLocation() {
        return selectedLocation;
    }
}
