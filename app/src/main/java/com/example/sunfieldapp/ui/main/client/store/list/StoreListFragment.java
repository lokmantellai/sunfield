package com.example.sunfieldapp.ui.main.client.store.list;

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

import com.example.sunfieldapp.R;
import com.example.sunfieldapp.data.api.ProductService;
import com.example.sunfieldapp.data.api.RetrofitClient;
import com.example.sunfieldapp.data.api.model.Product;
import com.example.sunfieldapp.databinding.FragmentStoreListBinding;
import com.example.sunfieldapp.ui.main.client.store.StoreViewModel;
import com.google.gson.Gson;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StoreListFragment extends Fragment {

    private FragmentStoreListBinding binding;
    private ProductAdapter adapter;
    private StoreViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentStoreListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(StoreViewModel.class);

        setupRecyclerView();
        fetchProducts();
    }

    private void setupRecyclerView() {
        adapter = new ProductAdapter(new ProductAdapter.OnProductClickListener() {
            @Override
            public void onProductClick(Product product) {
                Bundle args = new Bundle();
                args.putString("product_json", new Gson().toJson(product));
                Navigation.findNavController(requireView()).navigate(R.id.action_storeFragment_to_productDetailFragment, args);
            }


        });
        binding.productsRecyclerView.setAdapter(adapter);
    }

    private void fetchProducts() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.errorTextView.setVisibility(View.GONE);

        ProductService productService = RetrofitClient.getProductService(requireContext());
        productService.getAllProducts().enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(@NonNull Call<List<Product>> call, @NonNull Response<List<Product>> response) {
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    List<Product> products = response.body();
                    if (products.isEmpty()) {
                        binding.errorTextView.setVisibility(View.VISIBLE);
                    } else {
                        adapter.setProducts(products);
                        viewModel.setProducts(products);
                    }
                } else {
                    Toast.makeText(requireContext(), "Failed to load products", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Product>> call, @NonNull Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(requireContext(), "Failed to load products: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
