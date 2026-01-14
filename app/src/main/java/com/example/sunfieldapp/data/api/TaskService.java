package com.example.sunfieldapp.data.api;

import com.example.sunfieldapp.data.api.model.CreateTaskRequest;
import com.example.sunfieldapp.data.api.model.Task;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface TaskService {
    @POST("/api/tasks")
    Call<ResponseBody> createTask(
            @Header("Authorization") String token,
            @Body CreateTaskRequest request
    );
}
