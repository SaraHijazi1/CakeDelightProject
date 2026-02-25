package com.example.cakedelightproject;

import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class CartManager {

    private static final List<CartItem> items = new ArrayList<>();

    public static void addItem(String name, int price) {
        items.add(new CartItem(name, price));
    }

    public static void removeItem(int position) {
        if (position >= 0 && position < items.size()) {
            items.remove(position);
        }
    }

    public static List<CartItem> getItems() {
        return items;
    }

    public static int getTotal() {
        int total = 0;
        for (CartItem item : items) total += item.price;
        return total;
    }

    public static int getCount() {
        return items.size();
    }

    public static void clear() {
        items.clear();
    }
}