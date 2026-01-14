package com.example.sunfieldapp.data.api;

import com.example.sunfieldapp.data.api.model.Order;

import java.util.List;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface OrderService {

    @POST("/api/orders")
    Call<ResponseBody> placeOrder(
            @Header("Authorization") String token,
            @Body Map<String, Integer> body
    );

    @GET("/api/clients/my-orders")
    Call<List<Order>> getMyOrders(@Header("Authorization") String token);
}
