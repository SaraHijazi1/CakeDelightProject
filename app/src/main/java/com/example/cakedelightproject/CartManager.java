package com.example.cakedelightproject;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class CartManager {

    private static final String PREF_NAME = "cake_delight_cart";
    private static final String KEY_CART_PREFIX = "cart_items_";

    private static final List<CartItem> items = new ArrayList<>();
    private static Context appContext;

    public static void init(Context context) {
        if (context != null) {
            appContext = context.getApplicationContext();
        }
    }

    public static void setGuestMode() {
        items.clear();
    }

    public static void loadSavedCartForLoggedInUser() {
        if (appContext == null) return;
        loadCart();
    }

    public static void clearIfGuest() {
        if (!isLoggedIn()) {
            items.clear();
        }
    }

    public static void addItem(String name, int price) {
        items.add(new CartItem(name, price));

        if (isLoggedIn()) {
            saveCart();
        }
    }

    public static void removeItem(int position) {
        if (position >= 0 && position < items.size()) {
            items.remove(position);

            if (isLoggedIn()) {
                saveCart();
            }
        }
    }

    public static List<CartItem> getItems() {
        return items;
    }

    public static int getTotal() {
        int total = 0;
        for (CartItem item : items) {
            total += item.price;
        }
        return total;
    }

    public static int getCount() {
        return items.size();
    }

    public static void clear() {
        items.clear();

        if (isLoggedIn()) {
            saveCart();
        }
    }

    private static boolean isLoggedIn() {
        if (appContext == null) return false;

        SharedPreferences sp = appContext.getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        return sp.getBoolean("isLoggedIn", false);
    }

    private static String getCurrentUserKey() {
        if (appContext == null) return null;

        SharedPreferences sp = appContext.getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        return sp.getString("currentUserKey", null);
    }

    private static String getCartKey() {
        String userKey = getCurrentUserKey();
        if (userKey == null || userKey.isEmpty()) return null;
        return KEY_CART_PREFIX + userKey;
    }

    private static void saveCart() {
        if (appContext == null) return;

        try {
            String cartKey = getCartKey();
            if (cartKey == null) return;

            JSONArray jsonArray = new JSONArray();

            for (CartItem item : items) {
                jsonArray.put(item.toJson());
            }

            SharedPreferences sp = appContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            sp.edit().putString(cartKey, jsonArray.toString()).apply();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private static void loadCart() {
        if (appContext == null) return;

        try {
            String cartKey = getCartKey();
            items.clear();

            if (cartKey == null) return;

            SharedPreferences sp = appContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            String cartJson = sp.getString(cartKey, null);

            if (cartJson == null || cartJson.isEmpty()) return;

            JSONArray jsonArray = new JSONArray(cartJson);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                items.add(CartItem.fromJson(obj));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}