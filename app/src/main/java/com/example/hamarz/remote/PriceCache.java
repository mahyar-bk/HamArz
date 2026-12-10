package com.example.hamarz.remote;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.hamarz.remote.Prices.PriceResponse;
import com.google.gson.Gson;

public class PriceCache {
    private static final String PREF_NAME = "hamarz_price_cache";
    private static final String KEY_PRICE_RESPONSE = "key_cached_price_response";

    private static final Gson gson = new Gson();

    public static void saveResponse(Context context, PriceResponse response) {
        if (context == null || response == null) return;
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            String json = gson.toJson(response);
            prefs.edit().putString(KEY_PRICE_RESPONSE, json).apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static PriceResponse getResponse(Context context) {
        if (context == null) return null;
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            String json = prefs.getString(KEY_PRICE_RESPONSE, null);
            if (json != null && !json.isEmpty()) {
                return gson.fromJson(json, PriceResponse.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
