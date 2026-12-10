package com.example.hamarz.remote;

import retrofit2.Retrofit;

final class RetrofitService {
    static final ApiService API_SERVICE = new Retrofit.Builder()
            .baseUrl("https://app.blockp.ir/")
            .addConverterFactory(ProtoResponseBodyConverterFactory.create())
            .build()
            .create(ApiService.class);

    private RetrofitService() {}
}
