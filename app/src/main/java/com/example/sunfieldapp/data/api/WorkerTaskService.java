package com.example.sunfieldapp.data.api;

import com.example.sunfieldapp.data.api.model.WorkerTask;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface WorkerTaskService {
    @GET("/api/tasks/worker/{id}")
    Call<List<WorkerTask>> getWorkerTasks(
            @Header("Authorization") String token,
            @Path("id") int workerId
    );

    @GET("/api/tasks/{taskId}")
    Call<WorkerTask> getTaskById(
            @Header("Authorization") String token,
            @Path("taskId") int taskId
    );

    @POST("/api/tasks/{taskId}/confirm")
    Call<ResponseBody> confirmTask(
            @Header("Authorization") String token,
            @Path("taskId") int taskId
    );

    @POST("/api/tasks/{taskId}/reject")
    Call<ResponseBody> rejectTask(
            @Header("Authorization") String token,
            @Path("taskId") int taskId
    );

    @POST("/api/tasks/{taskId}/archive")
    Call<ResponseBody> archiveTask(
            @Header("Authorization") String token,
            @Path("taskId") int taskId
    );
}
