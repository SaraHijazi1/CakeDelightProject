package com.example.cakedelightproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PaymentActivity extends AppCompatActivity {

    private String selectedPay = ""; // "cash" or "credit"
    private TextView tvCartCount;
    private  String selectedWay = ""; // "Deliver" or "pickup"

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);


        tvCartCount = findViewById(R.id.tvCartCount);
        tvCartCount.setText(String.valueOf(CartManager.getCount()));


        findViewById(R.id.btnCash).setOnClickListener(v -> {
            selectedPay = "cash";
            Toast.makeText(this, "Cash selected", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnCreditCard).setOnClickListener(v -> {
            selectedPay = "credit";
            Toast.makeText(this, "Credit Card selected", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnDeliver).setOnClickListener(v -> {
            selectedWay = "Deliver";
            Toast.makeText(this, "Deliver selected", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnPickup).setOnClickListener(v -> {
            selectedWay = "Pickup";
            Toast.makeText(this, "Pickup selected", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnSubmit).setOnClickListener(v -> {
            EditText etName = findViewById(R.id.etName);
            EditText etAddress = findViewById(R.id.etAddress);
            EditText etPhone = findViewById(R.id.etPhoneNum);


            String name = etName.getText().toString().trim();
            String address = etAddress.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();

            if (name.isEmpty()) {
                etName.setError("Required");
                etName.requestFocus();
                Toast.makeText(this, "Please fill all information", Toast.LENGTH_SHORT).show();
                return;
            }

            if (address.isEmpty()) {
                etAddress.setError("Required");
                etAddress.requestFocus();
                Toast.makeText(this, "Please fill all information", Toast.LENGTH_SHORT).show();
                return;
            }

            if (phone.isEmpty()) {
                etPhone.setError("Required");
                etPhone.requestFocus();
                Toast.makeText(this, "Please fill all information", Toast.LENGTH_SHORT).show();
                return;
            }

            // (اختياري) فحص رقم الهاتف أرقام فقط وطوله مناسب
            if (!phone.matches("\\d{9,12}")) {
                etPhone.setError("Enter valid phone number");
                etPhone.requestFocus();
                return;
            }

            if (selectedPay.isEmpty()) {
                Toast.makeText(this, "Please choose payment method", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedPay.equals("credit")) {
                Intent intent = new Intent(PaymentActivity.this, CreditCardActivity.class);
                startActivity(intent);
                return;
            }
            if (selectedWay.isEmpty()) {
                Toast.makeText(this, "Please choose Deliver or Pickup", Toast.LENGTH_SHORT).show();
            }else {
                Toast.makeText(this, "Thanks For Choosing Cake Delight \uD83D\uDC97", Toast.LENGTH_LONG).show();
                  CartManager.clear();
                Intent intent = new Intent(PaymentActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }

        });

        findViewById(R.id.btnBack3).setOnClickListener(v -> finish());

    }
    @Override
    protected void onResume() {
        super.onResume();
        tvCartCount.setText(String.valueOf(CartManager.getCount()));
    }
}