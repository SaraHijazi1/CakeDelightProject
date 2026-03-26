package com.example.cakedelightproject;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        findViewById(R.id.btnExit).setOnClickListener(v -> finishAffinity());



        // Login
        findViewById(R.id.btnLogin).setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeActivity.this, LoginSignupActivity.class);
            startActivity(intent);
        });

        // Signup
        findViewById(R.id.btnSignup).setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeActivity.this, LoginSignupActivity.class);
            startActivity(intent);
        });

        // Guest
        findViewById(R.id.btnGuest).setOnClickListener(v -> {
            // نحفظ انه مش مسجل دخول
            SharedPreferences sp = getSharedPreferences("app_prefs", MODE_PRIVATE);
            sp.edit().putBoolean("isLoggedIn", false).apply();

            Intent intent = new Intent(WelcomeActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }
}