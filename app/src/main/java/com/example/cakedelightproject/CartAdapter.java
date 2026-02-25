package com.example.cakedelightproject;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.VH> {

    public interface OnCartChangedListener {
        void onCartChanged();
    }

    private final List<CartItem> items;
    private final OnCartChangedListener listener;

    public CartAdapter(List<CartItem> items, OnCartChangedListener listener) {
        this.items = items;
        this.listener = listener;
    }



    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        CartItem item = items.get(position);
        holder.tvName.setText(item.name);
        holder.tvPrice.setText(String.valueOf(item.price + " ₪"));

        holder.btnDelete.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                CartManager.removeItem(pos);
                notifyItemRemoved(pos);
                notifyItemRangeChanged(pos, items.size());

                if (listener != null) listener.onCartChanged(); // ✅ حدث التوتال
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice;
        ImageButton btnDelete;

        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvItemName);
            tvPrice = itemView.findViewById(R.id.tvItemPrice);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}