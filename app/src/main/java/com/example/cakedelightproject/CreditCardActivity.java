package com.example.cakedelightproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class CreditCardActivity extends AppCompatActivity {

    private EditText etCardNumber, etCardName, etExpiry, etCvv;
    private TextView tvCartCount;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_credit_card);

        etCardNumber = findViewById(R.id.etCardNumber);
        etCardName = findViewById(R.id.etHolderName);
        etExpiry = findViewById(R.id.etExpiry);
        etCvv = findViewById(R.id.etCvv);

        tvCartCount = findViewById(R.id.tvCartCount);
        tvCartCount.setText(String.valueOf(CartManager.getCount()));


        findViewById(R.id.btnGoBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnPayNow).setOnClickListener(v -> {
            String cardNumber = etCardNumber.getText().toString().trim();
            String name = etCardName.getText().toString().trim();
            String expiry = etExpiry.getText().toString().trim();
            String cvv = etCvv.getText().toString().trim();


            if (cardNumber.length() != 16) {
                etCardNumber.setError("Card number must be 16 digits");
                return;
            }

            if (!expiry.matches("(0[1-9]|1[0-2])/[0-9]{2}")) {
                etExpiry.setError("Use format MM/YY");
                return;
            }

            if (cvv.length() != 3) {
                etCvv.setError("CVV must be 3 digits");
                return;
            }

            if (cardNumber.isEmpty() || name.isEmpty() || expiry.isEmpty() || cvv.isEmpty()) {
                Toast.makeText(this, "Please fill card details", Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this, "Thanks For Choosing Cake Delight \uD83D\uDC97", Toast.LENGTH_LONG).show();
            CartManager.clear();
            Intent intent = new Intent(CreditCardActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        tvCartCount.setText(String.valueOf(CartManager.getCount()));
    }
}
