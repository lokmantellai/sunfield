package com.example.sunfieldapp.data.api;

import android.content.Context;

import com.example.sunfieldapp.utils.TokenManager;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    private static Retrofit retrofit = null;

    public static Retrofit getClient(Context context) {
        if (retrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            TokenManager tokenManager = new TokenManager(context.getApplicationContext());

            Interceptor authInterceptor = chain -> {
                Request original = chain.request();
                Request.Builder requestBuilder = original.newBuilder();
                
                String token = tokenManager.getToken();
                if (token != null) {
                    requestBuilder.header("Authorization", "Bearer " + token);
                }
                
                return chain.proceed(requestBuilder.build());
            };

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .addInterceptor(authInterceptor)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(ApiConfig.BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();
        }
        return retrofit;
    }

    public static ApiService getApiService(Context context) {
        return getClient(context).create(ApiService.class);
    }

    public static ProductService getProductService(Context context) {
        return getClient(context).create(ProductService.class);
    }

    public static OrderService getOrderService(Context context) {
        return getClient(context).create(OrderService.class);
    }

    public static TaskService getTaskService(Context context) {
        return getClient(context).create(TaskService.class);
    }

    public static WorkerService getWorkerService(Context context) {
        return getClient(context).create(WorkerService.class);
    }

    public static WorkerTaskService getWorkerTaskService(Context context) {
        return getClient(context).create(WorkerTaskService.class);
    }
}
