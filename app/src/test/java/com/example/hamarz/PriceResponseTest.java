package com.example.hamarz;

import com.example.hamarz.remote.Prices.PriceResponse;
import com.google.gson.Gson;
import com.google.protobuf.CodedOutputStream;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PriceResponseTest {
    @Test
    public void parsesPricesAndKeepsCurrencySeparateFromMeasurementUnit() throws IOException {
        ByteArrayOutputStream payload = new ByteArrayOutputStream();
        CodedOutputStream protobuf = CodedOutputStream.newInstance(payload);
        protobuf.writeString(1, "1405/09/19");
        protobuf.writeByteArray(3, encodeItem("ounce", "USD", "ounce"));
        protobuf.writeByteArray(4, encodeItem("trx", "IRT", "TRX"));
        protobuf.flush();

        PriceResponse prices = PriceResponse.parseFrom(new ByteArrayInputStream(payload.toByteArray()));

        assertTrue(prices.hasPrices());
        assertEquals("1405/09/19", prices.getDate());
        assertTrue(prices.getGoldItems().get(0).isPricedInUsDollars());
        assertEquals("trx", prices.getCryptoItems().get(0).getSymbol());
        assertFalse(prices.getCryptoItems().get(0).isPricedInUsDollars());
    }

    @Test
    public void emptyProtobufDoesNotCountAsRefreshedPrices() throws IOException {
        PriceResponse prices = PriceResponse.parseFrom(new ByteArrayInputStream(new byte[0]));

        assertFalse(prices.hasPrices());
    }

    @Test(expected = IOException.class)
    public void truncatedProtobufFailsInsteadOfReturningPrices() throws IOException {
        PriceResponse.parseFrom(new ByteArrayInputStream(new byte[]{34, 5, 10, 4, 't'}));
    }

    @Test
    public void legacyCacheStillReadsCurrencyWhenMeasurementUnitIsPresent() {
        String json = "{\"goldItems\":[{\"symbol\":\"ounce\",\"currency\":\"USD\",\"unit\":\"ounce\"}]}";
        PriceResponse prices = new Gson().fromJson(json, PriceResponse.class);

        assertTrue(prices.hasPrices());
        assertTrue(prices.getGoldItems().get(0).isPricedInUsDollars());
    }

    private byte[] encodeItem(String symbol, String currency, String unit) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        CodedOutputStream protobuf = CodedOutputStream.newInstance(bytes);
        protobuf.writeString(1, symbol);
        protobuf.writeString(3, "9500");
        protobuf.writeString(4, currency);
        protobuf.writeString(5, unit);
        protobuf.flush();
        return bytes.toByteArray();
    }
}
