package com.example.cakedelightproject;

import org.json.JSONException;
import org.json.JSONObject;

public class CartItem {
    public String name;
    public int price;


    public CartItem(String name, int price) {
        this.name = name;
        this.price = price;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("name", name);
        o.put("price", price);
        return o;
    }

    public static CartItem fromJson(JSONObject o) throws JSONException {
        return new CartItem(o.getString("name"), o.getInt("price"));
    }
}
