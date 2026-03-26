package com.example.cakedelightproject;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ShoppingCartActivity extends AppCompatActivity {

    private RecyclerView rvCart;
    private TextView tvTotal;
    private TextView tvCartCount;
    private TextView tvEmptyCart;
    private CartAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shopping_cart);

        CartManager.init(this);
        SharedPreferences sp = getSharedPreferences("app_prefs", MODE_PRIVATE);
        if (!sp.getBoolean("isLoggedIn", false)) {
            CartManager.setGuestMode();
        }


        findViewById(R.id.btnExit).setOnClickListener(v -> finishAffinity());

        findViewById(R.id.btnContinuePayment).setOnClickListener(v ->
                startActivity(new Intent(this, PaymentActivity.class)));

        findViewById(R.id.btnGoBack).setOnClickListener(v -> finish());

        tvCartCount = findViewById(R.id.tvCartCount);
        tvTotal = findViewById(R.id.tvTotalValue);
        rvCart = findViewById(R.id.rvCart);

        tvEmptyCart = findViewById(R.id.tvEmptyCart);

        adapter = new CartAdapter(CartManager.getItems(), this::updateTotal);

        rvCart.setLayoutManager(new LinearLayoutManager(this));
        rvCart.setAdapter(adapter);

        updateTotal();
    }

    @Override
    protected void onResume() {
        super.onResume();
        adapter.notifyDataSetChanged();
        SharedPreferences sp = getSharedPreferences("app_prefs", MODE_PRIVATE);
        if (!sp.getBoolean("isLoggedIn", false)) {
            CartManager.setGuestMode();
        }
        updateTotal();
    }

    private void updateTotal() {
        tvCartCount.setText(String.valueOf(CartManager.getCount()));
        tvTotal.setText("Total: " + CartManager.getTotal() + " ₪");

        if (CartManager.getItems().isEmpty()) {
            tvEmptyCart.setVisibility(View.VISIBLE);
            rvCart.setVisibility(View.GONE);
        } else {
            tvEmptyCart.setVisibility(View.GONE);
            rvCart.setVisibility(View.VISIBLE);
        }
    }
}