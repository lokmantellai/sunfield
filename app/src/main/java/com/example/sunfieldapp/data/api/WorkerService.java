package com.example.sunfieldapp.data.api;

import com.example.sunfieldapp.data.api.model.Worker;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;

public interface WorkerService {
    @GET("/api/workers")
    Call<List<Worker>> getWorkers(@Header("Authorization") String token);
}
