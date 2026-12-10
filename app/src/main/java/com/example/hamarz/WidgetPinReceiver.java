package com.example.hamarz;

import android.appwidget.AppWidgetManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public class WidgetPinReceiver extends BroadcastReceiver {

    public static final String ACTION_WIDGET_PINNED = "com.example.hamarz.ACTION_WIDGET_PINNED";
    public static final String EXTRA_ITEM_SYMBOL = "extra_item_symbol";
    public static final String EXTRA_ITEM_NAME = "extra_item_name";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;

        String action = intent.getAction();
        if (ACTION_WIDGET_PINNED.equals(action)) {
            int appWidgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
            String symbol = intent.getStringExtra(EXTRA_ITEM_SYMBOL);
            String name = intent.getStringExtra(EXTRA_ITEM_NAME);

            if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                // ذخیره‌سازی نماد و عنوان در SharedPreferences
                PriceWidgetProvider.saveWidgetPref(context, appWidgetId, symbol, name);

                // بروزرسانی آنی ویجت ایجاد شده
                AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
                PriceWidgetProvider.updateAppWidget(context, appWidgetManager, appWidgetId);

                String displayName = (name != null && !name.isEmpty()) ? name : symbol;
                Toast.makeText(context, "ویجت " + (displayName != null ? displayName : "") + " با موفقیت اضافه شد", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
