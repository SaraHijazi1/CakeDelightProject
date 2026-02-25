package com.example.cakedelightproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ShoppingCartActivity extends AppCompatActivity {

    private RecyclerView rvCart;
    private TextView tvTotal;
    private CartAdapter adapter;
    private TextView tvCartCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shopping_cart);

        findViewById(R.id.btnExit).setOnClickListener(v -> finishAffinity());


        findViewById(R.id.btnContinuePayment).setOnClickListener(v ->
                startActivity(new android.content.Intent(this, PaymentActivity.class)));

        tvCartCount = findViewById(R.id.tvCartCount);
        tvCartCount.setText(String.valueOf(CartManager.getCount()));


        rvCart = findViewById(R.id.rvCart);
        tvTotal = findViewById(R.id.tvTotalValue);

        adapter = new CartAdapter(CartManager.getItems(), this::updateTotal);
        rvCart.setLayoutManager(new LinearLayoutManager(this));
        rvCart.setAdapter(adapter);
        updateTotal();

        findViewById(R.id.btnGoBack).setOnClickListener(v -> finish());


    }

    @Override
    protected void onResume() {
        super.onResume();
        adapter.notifyDataSetChanged();
        updateTotal();
        tvCartCount.setText(String.valueOf(CartManager.getCount()));
    }


    private void updateTotal() {
        tvTotal.setText("Total: " + CartManager.getTotal() + " ₪");
    }
}