package com.example.hamarz.remote;

import retrofit2.Retrofit;

public class RetrofitService {
    public static final String API_URL = "https://app.blockp.ir/";
    public static Retrofit retrofit = new Retrofit.Builder()
            .baseUrl(API_URL)
            .addConverterFactory(ProtoResponseBodyConverterFactory.create())
            .build();

    public static ApiService apiservice = retrofit.create(ApiService.class);

    public static Retrofit getRetrofit() {
        return retrofit;
    }
}
