package com.example.hamarz.remote;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.hamarz.remote.Prices.PriceResponse;

import java.lang.annotation.Annotation;
import java.lang.reflect.Type;

import okhttp3.ResponseBody;
import retrofit2.Converter;
import retrofit2.Retrofit;

public class ProtoResponseBodyConverterFactory extends Converter.Factory {

    public static ProtoResponseBodyConverterFactory create() {
        return new ProtoResponseBodyConverterFactory();
    }

    @Nullable
    @Override
    public Converter<ResponseBody, ?> responseBodyConverter(@NonNull Type type, @NonNull Annotation[] annotations, @NonNull Retrofit retrofit) {
        if (type == PriceResponse.class) {
            return (Converter<ResponseBody, PriceResponse>) value -> {
                try (ResponseBody body = value) {
                    return PriceResponse.parseFrom(body.byteStream());
                }
            };
        }
        return null;
    }
}
