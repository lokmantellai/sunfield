package com.example.sunfieldapp.ui.main.client.store.list;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.sunfieldapp.R;
import com.example.sunfieldapp.data.api.ApiConfig;
import com.example.sunfieldapp.data.api.model.Product;
import com.example.sunfieldapp.databinding.ItemProductBinding;

import java.util.ArrayList;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private final List<Product> products = new ArrayList<>();
    private final OnProductClickListener listener;

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    public ProductAdapter(OnProductClickListener listener) {
        this.listener = listener;
    }

    public void setProducts(List<Product> newProducts) {
        products.clear();
        products.addAll(newProducts);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProductBinding binding = ItemProductBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ProductViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = products.get(position);
        holder.bind(product, listener);
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        private final ItemProductBinding binding;

        public ProductViewHolder(ItemProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Product product, OnProductClickListener listener) {
            binding.productName.setText(product.getName());
            binding.productPrice.setText(String.format("$%.2f", product.getPrice()));
            binding.sellerName.setText(String.format("%s %s", product.getSellerFirstname(), product.getSellerLastname()));

            String imagePath = product.getImage();
            String fullImageUrl;

            if (imagePath != null && (imagePath.startsWith("http://") || imagePath.startsWith("https://"))) {
                fullImageUrl = imagePath;
            } else if (imagePath != null) {
                String baseUrl = ApiConfig.IMAGE_BASE_URL;
                if (baseUrl.endsWith("/") && imagePath.startsWith("/")) {
                    fullImageUrl = baseUrl + imagePath.substring(1);
                } else if (!baseUrl.endsWith("/") && !imagePath.startsWith("/")) {
                    fullImageUrl = baseUrl + "/" + imagePath;
                } else {
                    fullImageUrl = baseUrl + imagePath;
                }
            } else {
                fullImageUrl = "";
            }

            Glide.with(binding.productImage.getContext())
                    .load(fullImageUrl)
                    .placeholder(R.drawable.logo)
                    .error(R.drawable.logo)
                    .into(binding.productImage);
            
            binding.getRoot().setOnClickListener(v -> listener.onProductClick(product));
            

        }
    }
}
