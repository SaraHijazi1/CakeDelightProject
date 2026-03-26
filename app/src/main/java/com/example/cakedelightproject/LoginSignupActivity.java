package com.example.cakedelightproject;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginSignupActivity extends AppCompatActivity {

    private TextView tvCartCount;
    private EditText etUsername, etPhone, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_signup);

        tvCartCount = findViewById(R.id.tvCartCount);
        etUsername = findViewById(R.id.etUsername);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);

        CartManager.init(this);
        CartManager.setGuestMode();

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        findViewById(R.id.btnCheck).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String name = etUsername.getText().toString().trim();
                String phone = etPhone.getText().toString().trim();
                String pass = etPassword.getText().toString().trim();

                if (name.isEmpty() || phone.isEmpty() || pass.isEmpty()) {
                    Toast.makeText(LoginSignupActivity.this, "Please fill all information", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!phone.matches("\\d{9,12}") || phone.length() != 10) {
                    etPhone.setError("Enter valid phone number");
                    etPhone.requestFocus();
                    return;
                }


                String userKey = name + "_" + phone + "_" + pass;

                SharedPreferences sp = getSharedPreferences("app_prefs", MODE_PRIVATE);
                sp.edit()
                        .putBoolean("isLoggedIn", true)
                        .putString("currentUserPhone", phone)
                        .putString("currentUserKey", userKey)
                        .putString("currentUsername", name)
                        .apply();

                CartManager.init(LoginSignupActivity.this);
                CartManager.loadSavedCartForLoggedInUser();

                Intent intent = new Intent(LoginSignupActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }
}