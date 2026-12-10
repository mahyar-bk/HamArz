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
        apiService = RetrofitService.API_SERVICE;
    }

    public static synchronized ApiRepository getInstance() {
        if (instance == null) {
            instance = new ApiRepository();
        }
        return instance;
    }

    public Call<PriceResponse> getData(Context context, Request callback) {
        Call<PriceResponse> request = apiService.getData();
        request.enqueue(new Callback<PriceResponse>() {
            @Override
            public void onResponse(@NonNull Call<PriceResponse> call, @NonNull Response<PriceResponse> response) {
                if (call.isCanceled()) return;
                PriceResponse prices = response.body();
                if (response.isSuccessful() && prices != null && prices.hasPrices()) {
                    PriceCache.saveResponse(context, prices);
                    callback.onSuccess(prices);
                } else {
                    callback.onFailure();
                }
            }

            @Override
            public void onFailure(@NonNull Call<PriceResponse> call, @NonNull Throwable error) {
                if (!call.isCanceled()) {
                    callback.onFailure();
                }
            }
        });
        return request;
    }
}
