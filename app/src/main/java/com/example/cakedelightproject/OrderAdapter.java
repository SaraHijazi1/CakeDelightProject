package com.example.cakedelightproject;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private final List<OrderEntity> orders;

    public OrderAdapter(List<OrderEntity> orders) {
        this.orders = orders;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        OrderEntity order = orders.get(position);

        holder.tvOrderName.setText("Name: " + order.username);
        holder.tvOrderTotal.setText("Total: " + order.total + " ₪");
        holder.tvOrderPayment.setText("Payment: " + order.paymentMethod);
        holder.tvOrderDelivery.setText("Delivery: " + order.deliveryMethod);

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        sdf.setTimeZone(java.util.TimeZone.getTimeZone("Asia/Jerusalem"));

        String date = sdf.format(new Date(order.timestamp));
        holder.tvOrderTime.setText("Time: " + date);
    }


    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderName, tvOrderTotal, tvOrderPayment, tvOrderDelivery, tvOrderTime;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderName = itemView.findViewById(R.id.tvOrderName);
            tvOrderTotal = itemView.findViewById(R.id.tvOrderTotal);
            tvOrderPayment = itemView.findViewById(R.id.tvOrderPayment);
            tvOrderDelivery = itemView.findViewById(R.id.tvOrderDelivery);
            tvOrderTime = itemView.findViewById(R.id.tvOrderTime);
        }
    }
}