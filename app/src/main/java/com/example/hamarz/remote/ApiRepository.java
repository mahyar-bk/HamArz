package com.example.hamarz.remote;

import android.content.Context;

import androidx.annotation.NonNull;

import com.example.hamarz.remote.Prices.PriceResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ApiRepository {
    private static ApiRepository instance;
    private final ApiService apiService;

    private ApiRepository() {
        apiService = RetrofitService.apiservice;
    }

    public static synchronized ApiRepository getInstance() {
        if (instance == null) {
            instance = new ApiRepository();
        }
        return instance;
    }

    public ApiService getTimeApiService() {
        return apiService;
    }

    public void getData(Context context, Request callback) {
        apiService.getData().enqueue(new Callback<PriceResponse>() {
            @Override
            public void onResponse(@NonNull Call<PriceResponse> call, @NonNull Response<PriceResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (context != null) {
                        PriceCache.saveResponse(context, response.body());
                    }
                    callback.onSuccess(response.body());
                } else {
                    callback.onNotSuccess("Failed with status code: " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<PriceResponse> call, @NonNull Throwable t) {
                callback.onError(t.getMessage() != null ? t.getMessage() : "Unknown error occurred");
            }
        });
    }

    public void getData(Request callback) {
        getData(null, callback);
    }
}
