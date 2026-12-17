package com.example.hamarz;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.hamarz.databinding.ActivityMainBinding;
import com.example.hamarz.remote.ApiRepository;
import com.example.hamarz.remote.Prices.PriceItem;
import com.example.hamarz.remote.Prices.PriceResponse;
import com.example.hamarz.remote.Request;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private RecyclerMainadapter adapter;

    private List<PriceItem> goldList = new ArrayList<>();
    private List<PriceItem> cryptoList = new ArrayList<>();
    private boolean isGoldTabSelected = true;
    private Call<PriceResponse> priceRequest;
    private boolean refreshRequested;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.hide(WindowInsetsCompat.Type.statusBars());
        controller.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        adapter = new RecyclerMainadapter();

        GridLayoutManager gridLayoutManager = new GridLayoutManager(this, 2);
        binding.recyclerView.setLayoutManager(gridLayoutManager);
        binding.recyclerView.setAdapter(adapter);

        binding.btnRefresh.setOnClickListener(v -> {
            v.animate().rotationBy(360f).setDuration(600).start();

            getPricesData(true);
        });

        binding.txtGold.setOnClickListener(v -> selectGoldTab());

        binding.txtArz.setOnClickListener(v -> selectArzTab());
    }

    @Override
    protected void onStart() {
        super.onStart();
        getPricesData(false);
    }

    private void selectGoldTab() {
        if (!isGoldTabSelected) {
            isGoldTabSelected = true;
            binding.txtGold.setTextColor(Color.parseColor("#D5A06D"));
            binding.txtGold.setTextSize(26);
            binding.txtArz.setTextSize(22);
            binding.txtArz.setTextColor(Color.parseColor("#808080"));
            adapter.setGoldList(goldList);
        }
    }

    private void selectArzTab() {
        if (isGoldTabSelected) {
            isGoldTabSelected = false;
            binding.txtArz.setTextColor(Color.parseColor("#D5A06D"));
            binding.txtArz.setTextSize(26);
            binding.txtGold.setTextSize(22);
            binding.txtGold.setTextColor(Color.parseColor("#808080"));
            adapter.setCryptoList(cryptoList);
        }
    }

    private void displayPrices(PriceResponse response) {
        if (response == null) return;

        String dateStr = response.getDate();
        String timeStr = response.getTime();
        StringBuilder updateText = new StringBuilder();
        if (dateStr != null && !dateStr.isEmpty()) {
            updateText.append(dateStr);
        }
        if (timeStr != null && !timeStr.isEmpty()) {
            if (updateText.length() > 0) updateText.append(" - ");
            updateText.append(timeStr);
        }

        if (updateText.length() > 0) {
            binding.textView4.setText(updateText);
        }

        if (response.getGoldItems() != null) {
            goldList = response.getGoldItems();
        }
        if (response.getCryptoItems() != null) {
            cryptoList = response.getCryptoItems();
        }

        if (isGoldTabSelected) {
            adapter.setGoldList(goldList);
        } else {
            adapter.setCryptoList(cryptoList);
        }
    }

    private void getPricesData(boolean manualRefresh) {
        if (manualRefresh) {
            refreshRequested = true;
            binding.btnRefresh.setEnabled(false);
        }
        if (priceRequest != null) {
            return;
        }

        priceRequest = ApiRepository.getInstance().getData(new Request() {
            @Override
            public void onSuccess(PriceResponse response) {
                if (isFinishing() || isDestroyed()) return;
                displayPrices(response);
                finishPriceRequest(true);
            }

            @Override
            public void onFailure() {
                if (isFinishing() || isDestroyed()) return;
                finishPriceRequest(false);
            }
        });
    }

    private void finishPriceRequest(boolean successful) {
        priceRequest = null;
        binding.btnRefresh.setEnabled(true);
        if (refreshRequested || (!successful && goldList.isEmpty() && cryptoList.isEmpty())) {
            int message = successful ? R.string.refresh_success : R.string.refresh_error;
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        }
        refreshRequested = false;
    }

    @Override
    protected void onDestroy() {
        if (priceRequest != null) {
            priceRequest.cancel();
        }
        super.onDestroy();
    }
}
