package com.example.hamarz;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.widget.RemoteViews;
import android.widget.Toast;

import com.example.hamarz.remote.ApiRepository;
import com.example.hamarz.remote.PriceCache;
import com.example.hamarz.remote.Prices.PriceItem;
import com.example.hamarz.remote.Prices.PriceResponse;
import com.example.hamarz.remote.Request;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PriceWidgetProvider extends AppWidgetProvider {

    public static final String ACTION_REFRESH_WIDGET = "com.example.hamarz.ACTION_REFRESH_WIDGET";
    private static final String PREFS_NAME = "com.example.hamarz.WIDGET_PREFS";
    private static final String PREF_SYMBOL_PREFIX = "widget_symbol_";
    private static final String PREF_NAME_PREFIX = "widget_name_";

    private static final NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.US);

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId);
        }
    }

    @Override
    public void onDeleted(Context context, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            deleteWidgetPref(context, appWidgetId);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null && ACTION_REFRESH_WIDGET.equals(intent.getAction())) {
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            int[] ids = appWidgetManager.getAppWidgetIds(new ComponentName(context, PriceWidgetProvider.class));
            for (int id : ids) {
                updateAppWidget(context, appWidgetManager, id);
            }
            Toast.makeText(context, "در حال بروزرسانی ویجت‌ها...", Toast.LENGTH_SHORT).show();
        } else {
            super.onReceive(context, intent);
        }
    }

    public static void updateAppWidget(Context context, AppWidgetManager appWidgetManager, int appWidgetId) {
        String savedSymbol = getWidgetSymbol(context, appWidgetId);
        String savedName = getWidgetName(context, appWidgetId);

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_price);

        if (!savedName.isEmpty()) {
            views.setTextViewText(R.id.txt_widget_title, savedName);
        }
        if (!savedSymbol.isEmpty()) {
            views.setTextViewText(R.id.txt_widget_symbol, savedSymbol);
        }

        // 1. کلیک روی دکمه بروزرسانی
        Intent refreshIntent = new Intent(context, PriceWidgetProvider.class);
        refreshIntent.setAction(ACTION_REFRESH_WIDGET);
        refreshIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId);

        PendingIntent refreshPendingIntent = PendingIntent.getBroadcast(
                context,
                appWidgetId,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.btn_widget_refresh, refreshPendingIntent);

        // 2. کلیک روی بدنه ویجت برای باز کردن اپلیکیشن
        Intent launchIntent = new Intent(context, MainActivity.class);
        PendingIntent launchPendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.widget_root, launchPendingIntent);

        // 3. بروزرسانی سریع اولیه از حافظه کش (در صورت وجود)
        PriceResponse cachedResponse = PriceCache.getResponse(context);
        if (cachedResponse != null) {
            bindWidgetWithResponse(views, appWidgetManager, appWidgetId, savedSymbol, savedName, cachedResponse);
        } else {
            appWidgetManager.updateAppWidget(appWidgetId, views);
        }

        // 4. دریافت اطلاعات جدید از سرور (پروتوباف)
        ApiRepository.getInstance().getData(context, new Request() {
            @Override
            public void onSuccess(PriceResponse response) {
                if (response == null) return;
                bindWidgetWithResponse(views, appWidgetManager, appWidgetId, savedSymbol, savedName, response);
            }

            @Override
            public void onNotSuccess(String message) {
                if (cachedResponse == null) {
                    appWidgetManager.updateAppWidget(appWidgetId, views);
                }
            }

            @Override
            public void onError(String error) {
                if (cachedResponse == null) {
                    appWidgetManager.updateAppWidget(appWidgetId, views);
                }
            }
        });
    }

    private static boolean bindWidgetWithResponse(RemoteViews views, AppWidgetManager appWidgetManager, int appWidgetId, String savedSymbol, String savedName, PriceResponse response) {
        if (response == null) return false;

        List<PriceItem> allItems = new ArrayList<>();
        if (response.getGoldItems() != null) {
            allItems.addAll(response.getGoldItems());
        }
        if (response.getCryptoItems() != null) {
            allItems.addAll(response.getCryptoItems());
        }

        PriceItem targetItem = null;

        // جستجو بر اساس نماد (symbol)
        if (!savedSymbol.isEmpty()) {
            for (PriceItem item : allItems) {
                if (item.getSymbol() != null && item.getSymbol().equalsIgnoreCase(savedSymbol)) {
                    targetItem = item;
                    break;
                }
            }
        }

        // جستجو بر اساس نام (name)
        if (targetItem == null && !savedName.isEmpty()) {
            for (PriceItem item : allItems) {
                if (item.getName() != null && item.getName().equalsIgnoreCase(savedName)) {
                    targetItem = item;
                    break;
                }
            }
        }

        // در صورت عدم یافتن، استفاده از اولین آیتم موجود
        if (targetItem == null && !allItems.isEmpty()) {
            targetItem = allItems.get(0);
        }

        if (targetItem != null) {
            bindWidgetData(views, targetItem, response.getTime(), response.getDate());
            appWidgetManager.updateAppWidget(appWidgetId, views);
            return true;
        }
        return false;
    }

    private static void bindWidgetData(RemoteViews views, PriceItem item, String time, String date) {
        String name = item.getName();
        if (name == null || name.isEmpty()) {
            name = item.getSymbol();
        }
        views.setTextViewText(R.id.txt_widget_title, name);
        views.setTextViewText(R.id.txt_widget_symbol, item.getSymbol() != null ? item.getSymbol() : "");

        // قیمت
        String rawPrice = item.getPrice();
        String formattedPrice = "0";
        if (rawPrice != null && !rawPrice.isEmpty()) {
            try {
                double parsedPrice = Double.parseDouble(rawPrice.replaceAll(",", ""));
                formattedPrice = numberFormat.format((long) parsedPrice);
            } catch (NumberFormatException e) {
                formattedPrice = rawPrice;
            }
        }
        views.setTextViewText(R.id.txt_widget_price, formattedPrice);

        // درصد تغییرات
        double changePercent = item.getChangePercent();
        String percentText;
        int percentColor;
        if (changePercent > 0) {
            percentText = String.format(Locale.US, "+%.2f%% ▲", changePercent);
            percentColor = Color.parseColor("#2ECC71"); // سبز
        } else if (changePercent < 0) {
            percentText = String.format(Locale.US, "%.2f%% ▼", changePercent);
            percentColor = Color.parseColor("#E74C3C"); // قرمز
        } else {
            percentText = String.format(Locale.US, "%.2f%%", changePercent);
            percentColor = Color.parseColor("#B0BEC5"); // خاکستری
        }
        views.setTextViewText(R.id.txt_widget_percent, percentText);
        views.setTextColor(R.id.txt_widget_percent, percentColor);

        // آیکون
        int iconResId = getItemIcon(item);
        views.setImageViewResource(R.id.img_widget_icon, iconResId);

        // زمان بروزرسانی
        StringBuilder timeBuilder = new StringBuilder("آخرین بروزرسانی: ");
        if (time != null && !time.isEmpty()) {
            timeBuilder.append(time);
        } else if (item.getUpdatedAt() != null && !item.getUpdatedAt().isEmpty()) {
            timeBuilder.append(item.getUpdatedAt());
        } else {
            timeBuilder.append("--:--");
        }
        views.setTextViewText(R.id.txt_widget_updated, timeBuilder.toString());
    }

    public static int getItemIcon(PriceItem item) {
        if (item == null) return R.drawable.gold;
        String symbol = item.getSymbol() != null ? item.getSymbol().trim().toLowerCase(Locale.ROOT) : "";
        String name = item.getName() != null ? item.getName().toLowerCase() : "";

        if (name.equals("دلار آمریکا")) {
            return R.drawable.usa;
        } else if (name.equals("یورو")) {
            return R.drawable.euro;
        } else if (name.equals("درهم امارات")) {
            return R.drawable.uae;
        } else if (name.equals("پوند انگلیس")) {
            return R.drawable.uk;
        }else if(name.equals("دلار کانادا")) {
            return R.drawable.ca;
        }else if(name.equals("لیر ترکیه")) {
            return R.drawable.tr;
        }else if(name.equals("ریال عمان")) {
            return R.drawable.om;
        }else if(name.equals("یوان چین")) {
            return R.drawable.ch;
        } else if (symbol.equals("trx") || name.equals("ترون")) {
            return R.drawable.tron;
        } else if (symbol.equals("usdt") || name.equals("تتر")) {
            return R.drawable.usdt;
        } else if (symbol.equals("ton") || name.contains("گرام")) {
            return R.drawable.ton;
        } else if (symbol.equals("btc")) {
            return R.drawable.coin_btc;
        } else if (symbol.equals("eth")) {
            return R.drawable.coin_eth;
        } else if (symbol.equals("bnb")) {
            return R.drawable.coin_bnb;
        } else if (symbol.equals("xrp")) {
            return R.drawable.coin_xrp;
        } else if (symbol.equals("sol")) {
            return R.drawable.coin_sol;
        } else if (symbol.equals("doge")) {
            return R.drawable.coin_doge;
        } else if (symbol.equals("ada")) {
            return R.drawable.coin_ada;
        } else if (symbol.equals("icp")) {
            return R.drawable.coin_icp;
        } else if (symbol.equals("avax")) {
            return R.drawable.coin_avax;
        } else if (symbol.equals("dot")) {
            return R.drawable.coin_dot;
        } else if (symbol.equals("link")) {
            return R.drawable.coin_link;
        } else if (symbol.equals("ltc")) {
            return R.drawable.coin_ltc;
        } else if (symbol.equals("bch")) {
            return R.drawable.coin_bch;
        } else if (symbol.equals("shib")) {
            return R.drawable.coin_shib;
        } else if (symbol.equals("uni")) {
            return R.drawable.coin_uni;
        } else if (symbol.equals("etc")) {
            return R.drawable.coin_etc;
        } else if (symbol.equals("xlm")) {
            return R.drawable.coin_xlm;
        } else if (symbol.equals("near")) {
            return R.drawable.coin_near;
        } else if (symbol.equals("sui")) {
            return R.drawable.coin_sui;
        } else if (symbol.equals("hbar")) {
            return R.drawable.coin_hbar;
        } else if (symbol.equals("xmr")) {
            return R.drawable.coin_xmr;
        } else if (symbol.equals("fil")) {
            return R.drawable.coin_fil;
        } else if (symbol.equals("atom")) {
            return R.drawable.coin_atom;
        } else if (symbol.equals("aave")) {
            return R.drawable.coin_aave;
        } else if (symbol.equals("pepe")) {
            return R.drawable.coin_pepe;
        } else if (symbol.equals("arb")) {
            return R.drawable.coin_arb;
        } else if (symbol.equals("pol")) {
            return R.drawable.coin_pol;
        }

        return R.drawable.gold;
    }

    public static void requestPinWidget(Context context, PriceItem item) {
        if (context == null || item == null) return;

        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && appWidgetManager.isRequestPinAppWidgetSupported()) {
            ComponentName provider = new ComponentName(context, PriceWidgetProvider.class);

            Intent successIntent = new Intent(context, WidgetPinReceiver.class);
            successIntent.setAction(WidgetPinReceiver.ACTION_WIDGET_PINNED);
            String symbol = item.getSymbol() != null ? item.getSymbol() : "";
            String name = item.getName() != null && !item.getName().isEmpty() ? item.getName() : symbol;

            successIntent.putExtra(WidgetPinReceiver.EXTRA_ITEM_SYMBOL, symbol);
            successIntent.putExtra(WidgetPinReceiver.EXTRA_ITEM_NAME, name);

            PendingIntent successCallback = PendingIntent.getBroadcast(
                    context,
                    (symbol + "_" + name).hashCode(),
                    successIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE
            );

            Bundle extras = new Bundle();
            appWidgetManager.requestPinAppWidget(provider, extras, successCallback);
            Toast.makeText(context, "درخواست افزودن ویجت " + name + " ارسال شد", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, "سنجاق کردن مستقیم ویجت در سیستم عامل شما پشتیبانی نمی‌شود. ویجت را به صورت دستی از منوی ویجت‌های گوشی اضافه کنید.", Toast.LENGTH_LONG).show();
        }
    }

    public static void saveWidgetPref(Context context, int appWidgetId, String symbol, String name) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putString(PREF_SYMBOL_PREFIX + appWidgetId, symbol != null ? symbol : "")
                .putString(PREF_NAME_PREFIX + appWidgetId, name != null ? name : "")
                .apply();
    }

    public static String getWidgetSymbol(Context context, int appWidgetId) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(PREF_SYMBOL_PREFIX + appWidgetId, "");
    }

    public static String getWidgetName(Context context, int appWidgetId) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(PREF_NAME_PREFIX + appWidgetId, "");
    }

    public static void deleteWidgetPref(Context context, int appWidgetId) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .remove(PREF_SYMBOL_PREFIX + appWidgetId)
                .remove(PREF_NAME_PREFIX + appWidgetId)
                .apply();
    }
}
