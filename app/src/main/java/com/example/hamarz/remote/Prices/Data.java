package com.example.hamarz.remote.Prices;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Data {

    @SerializedName("success")
    private int success;

    @SerializedName("message")
    private String message;

    @SerializedName("last_update")
    private String lastUpdate;

    @SerializedName("source")
    private String source;

    @SerializedName("data")
    private MarketData data;

    public int getSuccess() {
        return success;
    }

    public void setSuccess(int success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(String lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public MarketData getData() {
        return data;
    }

    public void setData(MarketData data) {
        this.data = data;
    }

    public static class MarketData {

        @SerializedName("golds")
        private List<GoldItem> golds;

        @SerializedName("currencies")
        private List<CurrencyItem> currencies;

        @SerializedName("cryptocurrencies")
        private List<CryptoItem> cryptocurrencies;

        public List<GoldItem> getGolds() {
            return golds;
        }

        public void setGolds(List<GoldItem> golds) {
            this.golds = golds;
        }

        public List<CurrencyItem> getCurrencies() {
            return currencies;
        }

        public void setCurrencies(List<CurrencyItem> currencies) {
            this.currencies = currencies;
        }

        public List<CryptoItem> getCryptocurrencies() {
            return cryptocurrencies;
        }

        public void setCryptocurrencies(List<CryptoItem> cryptocurrencies) {
            this.cryptocurrencies = cryptocurrencies;
        }
    }

    public static class GoldItem {

        @SerializedName("name")
        private String name;

        @SerializedName("label")
        private String label;

        @SerializedName("price")
        private long price;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        public long getPrice() {
            return price;
        }

        public void setPrice(long price) {
            this.price = price;
        }
    }

    public static class CurrencyItem {

        @SerializedName("name")
        private String name;

        @SerializedName("label")
        private String label;

        @SerializedName("price")
        private long price;

        @SerializedName("symbol")
        private String symbol;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        public long getPrice() {
            return price;
        }

        public void setPrice(long price) {
            this.price = price;
        }

        public String getSymbol() {
            return symbol;
        }

        public void setSymbol(String symbol) {
            this.symbol = symbol;
        }
    }

    public static class CryptoItem {

        @SerializedName("name")
        private String name;

        @SerializedName("label")
        private String label;

        @SerializedName("price")
        private long price;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        public long getPrice() {
            return price;
        }

        public void setPrice(long price) {
            this.price = price;
        }
    }
}