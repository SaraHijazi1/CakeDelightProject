package com.example.cakedelightproject;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "orders")
public class OrderEntity {


    @PrimaryKey(autoGenerate = true)
    public int id;

    public String userKey;
    public String username;
    public String phone;
    public int total;
    public String paymentMethod;
    public String deliveryMethod;
    public long timestamp;
}