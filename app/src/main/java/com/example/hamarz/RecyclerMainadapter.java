package com.example.hamarz;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hamarz.databinding.RecyclerMainItemsBinding;
import com.example.hamarz.remote.Prices.PriceItem;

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

            double changePercent = item.getChangePercent();
            if (changePercent > 0) {
                binding.txtPercent.setText(String.format(Locale.US, "+%.2f%% ▲", changePercent));
                binding.txtPercent.setTextColor(Color.parseColor("#2ECC71"));
            } else if (changePercent < 0) {
                binding.txtPercent.setText(String.format(Locale.US, "%.2f%% ▼", changePercent));
                binding.txtPercent.setTextColor(Color.parseColor("#E74C3C"));
            } else {
                binding.txtPercent.setText(String.format(Locale.US, "%.2f%%", changePercent));
                binding.txtPercent.setTextColor(Color.parseColor("#B0BEC5"));
            }

            binding.iconimg.setImageResource(getItemIcon(item));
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
    }

    @Override
    public int getItemCount() {
        return isGold ? goldList.size() : cryptoList.size();
    }

    private static int getItemIcon(PriceItem item) {
        if (item == null) return R.drawable.gold;
        String symbol = item.getSymbol() != null ? item.getSymbol().trim().toLowerCase(Locale.ROOT) : "";
        String name = item.getName();
        name = name == null ? "" : name;

        if (symbol.equals("trx") || name.equals("ترون")) {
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
}
