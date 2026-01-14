package com.example.sunfieldapp.data.api;

import com.example.sunfieldapp.data.api.model.Product;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;

public interface ProductService {

    @GET("/api/products")
    Call<List<Product>> getAllProducts();
}
