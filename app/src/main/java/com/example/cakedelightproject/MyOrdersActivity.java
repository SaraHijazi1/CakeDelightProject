package com.example.cakedelightproject;


import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MyOrdersActivity extends AppCompatActivity {

    private RecyclerView rvOrders;
    private OrderAdapter adapter;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_orders);

        rvOrders = findViewById(R.id.rvOrders);
        db = AppDatabase.getInstance(this);

        SharedPreferences sp = getSharedPreferences("app_prefs", MODE_PRIVATE);
        String currentUserKey = sp.getString("currentUserKey", "");

        List<OrderEntity> orders = db.orderDao().getOrdersByUserKey(currentUserKey);

        adapter = new OrderAdapter(orders);
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        rvOrders.setAdapter(adapter);

        findViewById(R.id.btnBackOrders).setOnClickListener(v -> finish());
    }
}