package com.example.cakedelightproject;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;


@Dao
public interface OrderDao {

    @Insert
    void insertOrder(OrderEntity order);

    @Query("SELECT * FROM orders WHERE userKey = :userKey ORDER BY id DESC")
    List<OrderEntity> getOrdersByUserKey(String userKey);
}