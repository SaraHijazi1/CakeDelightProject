package com.example.cakedelightproject;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class PaymentActivity extends AppCompatActivity {

    private static final String CHANNEL_ID = "cake_delight_orders";
    private static final int NOTIFICATION_PERMISSION_CODE = 200;

    private String selectedPay = "";
    private String selectedWay = "";
    private TextView tvCartCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        CartManager.init(this);
        createNotificationChannel();
        requestNotificationPermission();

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
                return;
            }

            Toast.makeText(this, "Thanks For Choosing Cake Delight 💗", Toast.LENGTH_LONG).show();
            showOrderNotification();
            CartManager.clear();

            Intent intent = new Intent(PaymentActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.btnBack3).setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        tvCartCount.setText(String.valueOf(CartManager.getCount()));
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIFICATION_PERMISSION_CODE
                );
            }
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Cake Delight Orders",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription("Order confirmation notifications");

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private void showOrderNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notification permission not granted", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("Order Confirmed 🍰")
                .setContentText("Cake Delight is preparing your order")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManagerCompat.from(this).notify(1, builder.build());
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == NOTIFICATION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notifications enabled", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Notifications permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}