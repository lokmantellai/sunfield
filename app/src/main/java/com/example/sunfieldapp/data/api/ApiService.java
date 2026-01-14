package com.example.sunfieldapp.data.api;

import com.example.sunfieldapp.data.api.model.LoginRequest;
import com.example.sunfieldapp.data.api.model.LoginResponse;
import com.example.sunfieldapp.data.api.model.Profile;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface ApiService {

    @POST("/api/clients/login")
    Call<LoginResponse> clientLogin(@Body LoginRequest request);

    @POST("/api/workers/login")
    Call<LoginResponse> workerLogin(@Body LoginRequest request);

    @GET("/api/clients/profile")
    Call<Profile> getClientProfile(@Header("Authorization") String token);

    @GET("/api/workers/profile")
    Call<Profile> getWorkerProfile(@Header("Authorization") String token);

    @POST("/api/clients/logout")
    Call<ResponseBody> clientLogout(@Header("Authorization") String token);

    @POST("/api/workers/logout")
    Call<ResponseBody> workerLogout(@Header("Authorization") String token);
}
