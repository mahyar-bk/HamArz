package com.example.hamarz;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hamarz.databinding.RecyclerMainItemsBinding;
import com.example.hamarz.remote.Prices.PriceItem;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RecyclerMainadapter extends RecyclerView.Adapter<RecyclerMainadapter.MainViewHolder> {

    private List<PriceItem> goldList = new ArrayList<>();
    private List<PriceItem> cryptoList = new ArrayList<>();
    private boolean isGold = true;

    private final NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.US);

    @SuppressLint("NotifyDataSetChanged")
    public void setGoldList(List<PriceItem> list) {
        this.goldList = list != null ? list : new ArrayList<>();
        this.isGold = true;
        notifyDataSetChanged();
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setCryptoList(List<PriceItem> list) {
        this.cryptoList = list != null ? list : new ArrayList<>();
        this.isGold = false;
        notifyDataSetChanged();
    }

    public class MainViewHolder extends RecyclerView.ViewHolder {

        private final RecyclerMainItemsBinding binding;

        public MainViewHolder(@NonNull RecyclerMainItemsBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        @SuppressLint("SetTextI18n")
        public void setData(PriceItem item) {
            // 1. نام یا عنوان آیتم
            String name = item.getName();
            String symbol = item.getSymbol();
            symbol = symbol == null ? "" : symbol.trim();
            boolean hasName = name != null && !name.trim().isEmpty();
            binding.TxtGold.setText(hasName ? name : symbol);

            boolean showSymbol = !isGold && hasName && !symbol.isEmpty()
                    && !symbol.equalsIgnoreCase(name.trim());
            binding.txtCurrencySymbol.setText(showSymbol ? symbol : "");
            binding.txtCurrencySymbol.setVisibility(showSymbol ? View.VISIBLE : View.GONE);

            binding.txtUnit.setText(item.isPricedInUsDollars()
                    ? R.string.price_currency_usd : R.string.price_currency_irt);
            // 2. قیمت (در صورت عددی بودن، به همراه کاما نمایش داده می‌شود)
            String rawPrice = item.getPrice();
            if (rawPrice != null && !rawPrice.isEmpty()) {
                try {
                    double parsedPrice = Double.parseDouble(rawPrice.replaceAll(",", ""));
                    binding.priceGold.setText(numberFormat.format((long) parsedPrice));
                } catch (NumberFormatException e) {
                    binding.priceGold.setText(rawPrice);
                }
            } else {
                binding.priceGold.setText("0");
            }

            // 4. درصد تغییرات
            double changePercent = item.getChangePercent();
            if (changePercent > 0) {
                binding.txtPercent.setText(String.format(Locale.US, "+%.2f%% ▲", changePercent));
                binding.txtPercent.setTextColor(Color.parseColor("#2ECC71")); // سبز
            } else if (changePercent < 0) {
                binding.txtPercent.setText(String.format(Locale.US, "%.2f%% ▼", changePercent));
                binding.txtPercent.setTextColor(Color.parseColor("#E74C3C")); // قرمز
            } else {
                binding.txtPercent.setText(String.format(Locale.US, "%.2f%%", changePercent));
                binding.txtPercent.setTextColor(Color.parseColor("#B0BEC5")); // خاکستری
            }

            // 5. انتخاب آیکون مناسب
            binding.iconimg.setImageResource(PriceWidgetProvider.getItemIcon(item));
        }
    }

    @NonNull
    @Override
    public MainViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        RecyclerMainItemsBinding binding = RecyclerMainItemsBinding.inflate(inflater, parent, false);
        return new MainViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MainViewHolder holder, int position) {
        PriceItem item = isGold ? goldList.get(position) : cryptoList.get(position);
        holder.setData(item);

        holder.itemView.setOnLongClickListener(v -> {
            showPinWidgetBottomSheet(v.getContext(), item);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return isGold ? goldList.size() : cryptoList.size();
    }

    @SuppressLint("SetTextI18n")
    private static void showPinWidgetBottomSheet(Context context, PriceItem item) {
        if (context == null || item == null) return;

        BottomSheetDialog dialog = new BottomSheetDialog(context, R.style.DarkBottomSheetDialogTheme);
        dialog.setContentView(R.layout.dialog_pin_widget_option);

        ImageView imgIcon = dialog.findViewById(R.id.dialog_item_icon);
        TextView txtName = dialog.findViewById(R.id.dialog_item_name);
        TextView txtPrice = dialog.findViewById(R.id.dialog_item_price);
        TextView txtPercent = dialog.findViewById(R.id.dialog_item_percent);
        View btnAdd = dialog.findViewById(R.id.btn_add_to_home);

        String name = item.getName();
        if (name == null || name.isEmpty()) {
            name = item.getSymbol();
        }
        txtName.setText(name);

        NumberFormat fmt = NumberFormat.getNumberInstance(Locale.US);
        String rawPrice = item.getPrice();
        String formattedPrice = "0";
        if (rawPrice != null && !rawPrice.isEmpty()) {
            try {
                double parsedPrice = Double.parseDouble(rawPrice.replaceAll(",", ""));
                formattedPrice = fmt.format((long) parsedPrice);
            } catch (NumberFormatException e) {
                formattedPrice = rawPrice;
            }
        }
        int unit = item.isPricedInUsDollars() ? R.string.price_currency_usd : R.string.price_currency_irt;
        txtPrice.setText(context.getString(R.string.price_with_currency, formattedPrice, context.getString(unit)));
        double changePercent = item.getChangePercent();
        if (changePercent > 0) {
            txtPercent.setText(String.format(Locale.US, "+%.2f%% ▲", changePercent));
            txtPercent.setTextColor(Color.parseColor("#2ECC71"));
        } else if (changePercent < 0) {
            txtPercent.setText(String.format(Locale.US, "%.2f%% ▼", changePercent));
            txtPercent.setTextColor(Color.parseColor("#E74C3C"));
        } else {
            txtPercent.setText(String.format(Locale.US, "%.2f%%", changePercent));
            txtPercent.setTextColor(Color.parseColor("#B0BEC5"));
        }

        int iconResId = PriceWidgetProvider.getItemIcon(item);
        imgIcon.setImageResource(iconResId);

        btnAdd.setOnClickListener(v -> {
            dialog.dismiss();
            PriceWidgetProvider.requestPinWidget(context, item);
        });

        dialog.show();
    }
}
