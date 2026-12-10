package com.example.hamarz.remote;

import android.content.Context;

import java.util.concurrent.TimeUnit;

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
        return getData(context, 0, callback);
    }

    public Call<PriceResponse> getData(Context context, int timeoutSeconds, Request callback) {
        Call<PriceResponse> request = apiService.getData();
        if (timeoutSeconds > 0) {
            request.timeout().timeout(timeoutSeconds, TimeUnit.SECONDS);
        }
        request.enqueue(new Callback<PriceResponse>() {
            @Override
            public void onResponse(@NonNull Call<PriceResponse> call, @NonNull Response<PriceResponse> response) {
                PriceResponse prices = response.body();
                if (!call.isCanceled() && response.isSuccessful() && prices != null && prices.hasPrices()) {
                    PriceCache.saveResponse(context, prices);
                    callback.onSuccess(prices);
                } else {
                    callback.onFailure();
                }
            }

            @Override
            public void onFailure(@NonNull Call<PriceResponse> call, @NonNull Throwable error) {
                callback.onFailure();
            }
        });
        return request;
    }
}
