package com.example.hamarz.remote.Prices;

import com.google.protobuf.CodedInputStream;
import java.io.IOException;

public class PriceItem {
    private String symbol = "";
    private String name = "";
    private String price = "";
    private String currency = "";
    private String unit = "";
    private double changePercent = 0.0;
    private String updatedAt = "";

    public PriceItem() {}

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public double getChangePercent() {
        return changePercent;
    }

    public void setChangePercent(double changePercent) {
        this.changePercent = changePercent;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public static PriceItem parseFrom(CodedInputStream input) throws IOException {
        PriceItem item = new PriceItem();
        while (true) {
            int tag = input.readTag();
            if (tag == 0) break;
            switch (tag) {
                case 10: // 1 << 3 | 2
                    item.symbol = input.readString();
                    break;
                case 18: // 2 << 3 | 2
                    item.name = input.readString();
                    break;
                case 26: // 3 << 3 | 2
                    item.price = input.readString();
                    break;
                case 34: // 4 << 3 | 2
                    item.currency = input.readString();
                    break;
                case 42: // 5 << 3 | 2
                    item.unit = input.readString();
                    break;
                case 49: // 6 << 3 | 1
                    item.changePercent = input.readDouble();
                    break;
                case 58: // 7 << 3 | 2
                    item.updatedAt = input.readString();
                    break;
                default:
                    input.skipField(tag);
                    break;
            }
        }
        return item;
    }
}
