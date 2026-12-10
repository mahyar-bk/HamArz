package com.example.hamarz.remote.Prices;

import com.google.protobuf.CodedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class PriceResponse {
    private String date = "";
    private String time = "";
    private List<PriceItem> goldItems = new ArrayList<>();
    private List<PriceItem> cryptoItems = new ArrayList<>();

    public PriceResponse() {}

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public List<PriceItem> getGoldItems() {
        return goldItems;
    }

    public void setGoldItems(List<PriceItem> goldItems) {
        this.goldItems = goldItems;
    }

    public List<PriceItem> getCryptoItems() {
        return cryptoItems;
    }

    public void setCryptoItems(List<PriceItem> cryptoItems) {
        this.cryptoItems = cryptoItems;
    }

    public static PriceResponse parseFrom(byte[] data) throws IOException {
        return parseFrom(CodedInputStream.newInstance(data));
    }

    public static PriceResponse parseFrom(InputStream input) throws IOException {
        return parseFrom(CodedInputStream.newInstance(input));
    }

    public static PriceResponse parseFrom(CodedInputStream input) throws IOException {
        PriceResponse response = new PriceResponse();
        while (true) {
            int tag = input.readTag();
            if (tag == 0) break;
            switch (tag) {
                case 10: // 1 << 3 | 2
                    response.date = input.readString();
                    break;
                case 18: // 2 << 3 | 2
                    response.time = input.readString();
                    break;
                case 26: // 3 << 3 | 2
                    int lengthGold = input.readRawVarint32();
                    int oldLimitGold = input.pushLimit(lengthGold);
                    response.goldItems.add(PriceItem.parseFrom(input));
                    input.checkLastTagWas(0);
                    input.popLimit(oldLimitGold);
                    break;
                case 34: // 4 << 3 | 2
                    int lengthCrypto = input.readRawVarint32();
                    int oldLimitCrypto = input.pushLimit(lengthCrypto);
                    response.cryptoItems.add(PriceItem.parseFrom(input));
                    input.checkLastTagWas(0);
                    input.popLimit(oldLimitCrypto);
                    break;
                default:
                    input.skipField(tag);
                    break;
            }
        }
        return response;
    }
}
