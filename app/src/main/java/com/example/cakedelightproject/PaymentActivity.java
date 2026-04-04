package com.example.cakedelightproject;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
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
    private TextView tvTimer;
    private View btnCancelOrder;
    private View btnModify;
    private View countdownCard;
    private ProgressBar progressCountdown;

    private CountDownTimer countDownTimer;
    private boolean isConfirmed = false;
    AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        db = AppDatabase.getInstance(this);

        CartManager.init(this);
        createNotificationChannel();
        requestNotificationPermission();

        tvCartCount = findViewById(R.id.tvCartCount);
        tvTimer = findViewById(R.id.tvTimer);
        btnCancelOrder = findViewById(R.id.btnCancelOrder);
        btnModify = findViewById(R.id.btnModify);
        countdownCard = findViewById(R.id.countdownCard);
        progressCountdown = findViewById(R.id.progressCountdown);

        tvCartCount.setText(String.valueOf(CartManager.getCount()));
        countdownCard.setVisibility(View.GONE);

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
                if (selectedWay.isEmpty()) {
                    Toast.makeText(this, "Please choose Deliver or Pickup", Toast.LENGTH_SHORT).show();
                    return;
                }

                Intent intent = new Intent(PaymentActivity.this, CreditCardActivity.class);
                intent.putExtra("deliveryMethod", selectedWay);
                startActivity(intent);
                return;
            }

            if (selectedWay.isEmpty()) {
                Toast.makeText(this, "Please choose Deliver or Pickup", Toast.LENGTH_SHORT).show();
                return;
            }

            if (countDownTimer != null) {
                countDownTimer.cancel();
            }

            isConfirmed = false;
            countdownCard.setVisibility(View.VISIBLE);
            progressCountdown.setProgress(10);
            btnCancelOrder.setVisibility(View.VISIBLE);
            btnModify.setVisibility(View.VISIBLE);

            Toast.makeText(this, "You can cancel or edit your order in 10 seconds ⏳", Toast.LENGTH_LONG).show();
            startCountdown();
        });

        btnCancelOrder.setOnClickListener(v -> {
            if (!isConfirmed && countDownTimer != null) {
                countDownTimer.cancel();
                tvTimer.setText("Order Cancelled ❌");
                progressCountdown.setProgress(0);
                btnCancelOrder.setVisibility(View.GONE);
                btnModify.setVisibility(View.GONE);
                Toast.makeText(this, "Order cancelled", Toast.LENGTH_SHORT).show();
            }
        });

        btnModify.setOnClickListener(v -> {
            if (!isConfirmed && countDownTimer != null) {
                countDownTimer.cancel();
                startActivity(new Intent(PaymentActivity.this, ShoppingCartActivity.class));
            }
        });

        findViewById(R.id.btnBack3).setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        tvCartCount.setText(String.valueOf(CartManager.getCount()));
    }

    private void startCountdown() {
        tvTimer.setText("10 seconds remaining");
        progressCountdown.setProgress(10);

        countDownTimer = new CountDownTimer(10000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int secondsLeft = (int) (millisUntilFinished / 1000);
                tvTimer.setText(secondsLeft + " seconds remaining");
                progressCountdown.setProgress(secondsLeft);
            }

            @Override
            public void onFinish() {
                tvTimer.setText("Order Confirmed ✅");
                isConfirmed = true;
                progressCountdown.setProgress(0);
                btnCancelOrder.setVisibility(View.GONE);
                btnModify.setVisibility(View.GONE);

                tvTimer.postDelayed(() -> {

                    OrderEntity order = new OrderEntity();

                    SharedPreferences sp = getSharedPreferences("app_prefs", MODE_PRIVATE);
                    String currentPhone = sp.getString("currentUserPhone", "");
                    String currentUserKey = sp.getString("currentUserKey", "");
                    String currentUsername = sp.getString("currentUsername", "");

                    order.userKey = currentUserKey;
                    order.username = currentUsername;
                    order.phone = currentPhone;
                    order.total = CartManager.getTotal();
                    order.paymentMethod = selectedPay;
                    order.deliveryMethod = selectedWay;
                    order.timestamp = System.currentTimeMillis();

                    db.orderDao().insertOrder(order);

                    scheduleReminder(selectedWay);

                    Toast.makeText(PaymentActivity.this, "Order saved ✅", Toast.LENGTH_LONG).show();

                    showOrderNotification();
                    CartManager.clear();

                    Intent intent = new Intent(PaymentActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();

                }, 1500);
            }

        }.start();
    }

    private void scheduleReminder(String deliveryMethod) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);

        Intent intent = new Intent(this, OrderReminderReceiver.class);

        if ("Pickup".equalsIgnoreCase(deliveryMethod)) {
            intent.putExtra("type", "pickup");
        } else {
            intent.putExtra("type", "delivery");
        }

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                (int) System.currentTimeMillis(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        long triggerTime = System.currentTimeMillis() + (6 * 60 * 1000);

        if (alarmManager != null) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
        }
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
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Order confirmation notifications");
            channel.enableVibration(true);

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
                .setCategory(NotificationCompat.CATEGORY_MESSAGE)
                .setAutoCancel(true)
                .setDefaults(NotificationCompat.DEFAULT_ALL);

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