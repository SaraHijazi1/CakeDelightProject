package com.example.cakedelightproject;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private TextView tvCartCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        CartManager.init(this);

        SharedPreferences sp = getSharedPreferences("app_prefs", MODE_PRIVATE);
        if (!sp.getBoolean("isLoggedIn", false)) {
            CartManager.setGuestMode();
        }

        findViewById(R.id.btnExit).setOnClickListener(v -> finishAffinity());

        drawerLayout = findViewById(R.id.drawerLayout);
        tvCartCount = findViewById(R.id.tvCartCount);

        AppCompatButton btnMenu = findViewById(R.id.btnMenu);

        TextView navCake = findViewById(R.id.nav_cake);
        TextView navEclair = findViewById(R.id.nav_eclair);
        TextView navDonuts = findViewById(R.id.nav_donuts);
        TextView navCupcake = findViewById(R.id.nav_cupcake);
        TextView navTarts = findViewById(R.id.nav_tarts);
        TextView navCinnamon = findViewById(R.id.nav_cinnamon);
        TextView navOrders = findViewById(R.id.nav_orders);


        //  My Orders (المهم)
        navOrders.setOnClickListener(v -> {

            SharedPreferences mo = getSharedPreferences("app_prefs", MODE_PRIVATE);
            boolean isLogged = mo.getBoolean("isLoggedIn", false);

            if (isLogged) {
                startActivity(new Intent(MainActivity.this, MyOrdersActivity.class));
            } else {
                showDialogOrders();
            }

            drawerLayout.closeDrawer(GravityCompat.START);
        });

        navCake.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            drawerLayout.closeDrawer(GravityCompat.START);
            finish();
        });

        navEclair.setOnClickListener(v -> {
            startActivity(new Intent(this, EclairActivity.class));
            drawerLayout.closeDrawer(GravityCompat.START);
            finish();
        });

        navDonuts.setOnClickListener(v -> {
            startActivity(new Intent(this, DonutsActivity.class));
            drawerLayout.closeDrawer(GravityCompat.START);
            finish();
        });

        navCupcake.setOnClickListener(v -> {
            startActivity(new Intent(this, CupcakeActivity.class));
            drawerLayout.closeDrawer(GravityCompat.START);
            finish();
        });

        navTarts.setOnClickListener(v -> {
            startActivity(new Intent(this, TartsActivity.class));
            drawerLayout.closeDrawer(GravityCompat.START);
            finish();
        });

        navCinnamon.setOnClickListener(v -> {
            startActivity(new Intent(this, CinnamonActivity.class));
            drawerLayout.closeDrawer(GravityCompat.START);
            finish();
        });

        updateCartCount();

        btnMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        findViewById(R.id.cartPill).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ShoppingCartActivity.class);
            startActivity(intent);
        });

        View.OnClickListener addToCartListener = v -> {
            if (!isLoggedIn()) {
                showLoginRequiredDialog();
                return;
            }

            int id = v.getId();

            if (id == R.id.btnAddToCart1) {
                CartManager.addItem("Chocolate Cake", 150);
            } else if (id == R.id.btnAddToCart2) {
                CartManager.addItem("Strawberry Cream Cake", 170);
            } else if (id == R.id.btnAddToCart3) {
                CartManager.addItem("Caramel Pecan Cake", 170);
            } else if (id == R.id.btnAddToCart4) {
                CartManager.addItem("Blueberry Lemon Cake", 190);
            } else if (id == R.id.btnAddToCart5) {
                CartManager.addItem("Oreo Cake", 150);
            } else if (id == R.id.btnAddToCart6) {
                CartManager.addItem("White Chocolate Raspberry Cake", 190);
            }

            animateAddToCart(v);
            updateCartCount();
            Toast.makeText(this, "Added to cart 🛒", Toast.LENGTH_SHORT).show();
        };

        findViewById(R.id.btnAddToCart1).setOnClickListener(addToCartListener);
        findViewById(R.id.btnAddToCart2).setOnClickListener(addToCartListener);
        findViewById(R.id.btnAddToCart3).setOnClickListener(addToCartListener);
        findViewById(R.id.btnAddToCart4).setOnClickListener(addToCartListener);
        findViewById(R.id.btnAddToCart5).setOnClickListener(addToCartListener);
        findViewById(R.id.btnAddToCart6).setOnClickListener(addToCartListener);
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences sp = getSharedPreferences("app_prefs", MODE_PRIVATE);
        if (!sp.getBoolean("isLoggedIn", false)) {
            CartManager.setGuestMode();
        }
        updateCartCount();
    }

    private void updateCartCount() {
        tvCartCount.setText(String.valueOf(CartManager.getCount()));
    }

    private void animateAddToCart(View view) {
        view.animate()
                .scaleX(0.9f)
                .scaleY(0.9f)
                .setDuration(120)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .withEndAction(() -> view.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(120)
                        .start())
                .start();
    }

    private boolean isLoggedIn() {
        SharedPreferences sp = getSharedPreferences("app_prefs", MODE_PRIVATE);
        return sp.getBoolean("isLoggedIn", false);
    }

    private void showLoginRequiredDialog() {
        android.app.Dialog dialog = new android.app.Dialog(this);
        dialog.setContentView(R.layout.dialog_login_required);

        dialog.getWindow().setBackgroundDrawable(
                new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT)
        );

        dialog.findViewById(R.id.btnCancelDialog).setOnClickListener(v -> dialog.dismiss());

        dialog.findViewById(R.id.btnOkDialog).setOnClickListener(v -> {
            dialog.dismiss();
            startActivity(new Intent(MainActivity.this, LoginSignupActivity.class));
        });

        dialog.show();
    }

    private void showDialogOrders() {
        android.app.Dialog dialog = new android.app.Dialog(this);
        dialog.setContentView(R.layout.dialog_orders);

        dialog.getWindow().setBackgroundDrawable(
                new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT)
        );

        dialog.findViewById(R.id.btnCancelDialog).setOnClickListener(v -> dialog.dismiss());

        dialog.findViewById(R.id.btnOkDialog).setOnClickListener(v -> {
            dialog.dismiss();
            startActivity(new Intent(MainActivity.this, LoginSignupActivity.class));
        });

        dialog.show();
    }
}