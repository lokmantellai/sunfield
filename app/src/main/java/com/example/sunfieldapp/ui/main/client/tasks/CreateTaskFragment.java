package com.example.sunfieldapp.ui.main.client.tasks;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.sunfieldapp.data.api.OrderService;
import com.example.sunfieldapp.data.api.RetrofitClient;
import com.example.sunfieldapp.data.api.TaskService;
import com.example.sunfieldapp.data.api.WorkerService;
import com.example.sunfieldapp.data.api.model.CreateTaskRequest;
import com.example.sunfieldapp.data.api.model.Order;
import com.example.sunfieldapp.data.api.model.Worker;
import com.example.sunfieldapp.databinding.FragmentCreateTaskBinding;
import com.example.sunfieldapp.utils.TokenManager;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CreateTaskFragment extends Fragment {

    private FragmentCreateTaskBinding binding;
    private OrderCheckboxAdapter orderAdapter;
    private WorkerAdapter workerAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCreateTaskBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        orderAdapter = new OrderCheckboxAdapter();
        binding.rvOrders.setAdapter(orderAdapter);

        workerAdapter = new WorkerAdapter();
        binding.rvWorkers.setAdapter(workerAdapter);

        fetchOrders();
        fetchWorkers();

        binding.btnSubmitTask.setOnClickListener(v -> submitTask());
    }

    private void fetchOrders() {
        binding.progressBar.setVisibility(View.VISIBLE);
        TokenManager tokenManager = new TokenManager(requireContext());
        String token = "Bearer " + tokenManager.getToken();

        OrderService orderService = RetrofitClient.getOrderService(requireContext());
        orderService.getMyOrders(token).enqueue(new Callback<List<Order>>() {
            @Override
            public void onResponse(@NonNull Call<List<Order>> call, @NonNull Response<List<Order>> response) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    orderAdapter.setOrders(response.body());
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Order>> call, @NonNull Throwable t) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(requireContext(), "Failed to load orders", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchWorkers() {
        binding.progressBar.setVisibility(View.VISIBLE);
        TokenManager tokenManager = new TokenManager(requireContext());
        String token = "Bearer " + tokenManager.getToken();

        WorkerService workerService = RetrofitClient.getWorkerService(requireContext());
        workerService.getWorkers(token).enqueue(new Callback<List<Worker>>() {
            @Override
            public void onResponse(@NonNull Call<List<Worker>> call, @NonNull Response<List<Worker>> response) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    workerAdapter.setWorkers(response.body());
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Worker>> call, @NonNull Throwable t) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(requireContext(), "Failed to load workers", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void submitTask() {
        String description = binding.etDescription.getText().toString().trim();
        List<Integer> selectedProductIds = orderAdapter.getSelectedProductItemIds();
        int selectedWorkerId = workerAdapter.getSelectedWorkerId();

        if (description.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter description", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedProductIds.isEmpty()) {
            Toast.makeText(requireContext(), "Please select at least one product", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedWorkerId == -1) {
            Toast.makeText(requireContext(), "Please select a worker", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnSubmitTask.setEnabled(false);
        binding.progressBar.setVisibility(View.VISIBLE);

        TokenManager tokenManager = new TokenManager(requireContext());
        String token = "Bearer " + tokenManager.getToken();

        CreateTaskRequest request = new CreateTaskRequest(description, selectedWorkerId, selectedProductIds);
        TaskService taskService = RetrofitClient.getTaskService(requireContext());

        taskService.createTask(token, request).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    Toast.makeText(requireContext(), "Task created successfully", Toast.LENGTH_SHORT).show();
                    Navigation.findNavController(requireView()).popBackStack();
                } else {
                    binding.btnSubmitTask.setEnabled(true);
                    Toast.makeText(requireContext(), "Failed to create task", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);
                binding.btnSubmitTask.setEnabled(true);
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
