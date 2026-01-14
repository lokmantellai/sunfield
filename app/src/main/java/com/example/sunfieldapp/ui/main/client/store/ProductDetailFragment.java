package com.example.sunfieldapp.ui.main.client.store;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.bumptech.glide.Glide;
import com.example.sunfieldapp.R;
import com.example.sunfieldapp.data.api.ApiConfig;
import com.example.sunfieldapp.data.api.OrderService;
import com.example.sunfieldapp.data.api.RetrofitClient;
import com.example.sunfieldapp.data.api.model.Product;
import com.example.sunfieldapp.databinding.FragmentProductDetailBinding;
import com.example.sunfieldapp.utils.TokenManager;
import com.google.gson.Gson;

import java.util.HashMap;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductDetailFragment extends Fragment {

    private FragmentProductDetailBinding binding;
    private Product product;
    private StoreViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProductDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(StoreViewModel.class);

        if (getArguments() != null) {
            String productJson = getArguments().getString("product_json");
            if (productJson != null) {
                product = new Gson().fromJson(productJson, Product.class);
                displayProductDetails();
            }
        }
    }

    private void displayProductDetails() {
        if (product == null) return;

        binding.productName.setText(product.getName());
        binding.productPrice.setText(String.format("$%.2f", product.getPrice()));
        binding.productDescription.setText(product.getDescription());
        
        String sellerName = product.getSellerFirstname() + " " + product.getSellerLastname();
        binding.sellerName.setText(sellerName);

        // Display phone number or "Unavailable"
        String phone = product.getSellerPhoneNumber();
        if (phone != null && !phone.trim().isEmpty()) {
            binding.sellerPhone.setText("Phone: " + phone);
            binding.callButton.setVisibility(View.VISIBLE);
        } else {
            binding.sellerPhone.setText("Phone: Unavailable");
            binding.callButton.setVisibility(View.GONE);
        }

        binding.callButton.setOnClickListener(v -> {
            if (phone != null) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + phone));
                startActivity(intent);
            }
        });

        binding.btnViewOnMap.setOnClickListener(v -> {
            viewModel.setSelectedProduct(product);
            viewModel.setSelectedTab(1); // Switch to Map tab
            Navigation.findNavController(requireView()).popBackStack(); 
        });

        binding.orderButton.setOnClickListener(v -> placeOrder());

        // Load product image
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

        Glide.with(this)
                .load(fullImageUrl)
                .placeholder(R.drawable.logo)
                .error(R.drawable.logo)
                .into(binding.productImage);
    }

    private void placeOrder() {
        if (product == null) return;

        binding.orderButton.setEnabled(false);

        TokenManager tokenManager = new TokenManager(requireContext());
        String token = "Bearer " + tokenManager.getToken();

        OrderService orderService = RetrofitClient.getOrderService(requireContext());
        Map<String, Integer> body = new HashMap<>();
        body.put("productItemId", product.getProductId());

        orderService.placeOrder(token, body).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(requireContext(), "Order placed successfully", Toast.LENGTH_SHORT).show();
                    binding.orderButton.setText("Ordered");
                } else {
                    binding.orderButton.setEnabled(true);
                    Toast.makeText(requireContext(), "Failed to place order", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                binding.orderButton.setEnabled(true);
                Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
