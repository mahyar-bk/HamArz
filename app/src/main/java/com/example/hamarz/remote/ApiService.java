package com.example.hamarz.remote;

import com.example.hamarz.remote.Prices.PriceResponse;

import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiService {
    @GET("price")
    Call<PriceResponse> getData();
}
