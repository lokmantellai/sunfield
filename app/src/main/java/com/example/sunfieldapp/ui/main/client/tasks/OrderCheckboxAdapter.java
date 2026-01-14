package com.example.sunfieldapp.ui.main.client.tasks;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sunfieldapp.R;
import com.example.sunfieldapp.data.api.model.Order;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class OrderCheckboxAdapter extends RecyclerView.Adapter<OrderCheckboxAdapter.OrderViewHolder> {

    private List<Order> orders = new ArrayList<>();
    private final Set<Integer> selectedProductItemIds = new HashSet<>();

    public void setOrders(List<Order> orders) {
        this.orders = orders;
        notifyDataSetChanged();
    }

    public List<Integer> getSelectedProductItemIds() {
        return new ArrayList<>(selectedProductItemIds);
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order_checkbox, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orders.get(position);
        holder.bind(order);
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    class OrderViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkBox;
        TextView tvProductName, tvPrice;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.checkBox);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
        }

        public void bind(Order order) {
            tvProductName.setText(order.getProductName());
            tvPrice.setText(String.format("$%.2f", order.getPrice()));
            
            checkBox.setOnCheckedChangeListener(null);
            checkBox.setChecked(selectedProductItemIds.contains(order.getProductItemId()));
            
            checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    selectedProductItemIds.add(order.getProductItemId());
                } else {
                    selectedProductItemIds.remove(order.getProductItemId());
                }
            });
        }
    }
}
