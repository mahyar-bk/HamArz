package com.example.hamarz.remote;

import com.example.hamarz.remote.Prices.PriceResponse;

public interface Request {
    void onSuccess(PriceResponse response);
    void onNotSuccess(String message);
    void onError(String error);
}
