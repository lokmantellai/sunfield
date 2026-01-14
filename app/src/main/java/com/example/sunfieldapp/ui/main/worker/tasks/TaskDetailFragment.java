package com.example.sunfieldapp.ui.main.worker.tasks;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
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

import com.example.sunfieldapp.data.api.RetrofitClient;
import com.example.sunfieldapp.data.api.WorkerTaskService;
import com.example.sunfieldapp.data.api.model.WorkerTask;
import com.example.sunfieldapp.databinding.FragmentTaskDetailBinding;
import com.example.sunfieldapp.ui.main.client.tasks.TaskStatusMapper;
import com.example.sunfieldapp.utils.TokenManager;
import com.google.gson.Gson;

import org.osmdroid.util.GeoPoint;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TaskDetailFragment extends Fragment {

    private FragmentTaskDetailBinding binding;
    private int taskId;
    private WorkerTask task;
    private WorkerTasksViewModel sharedViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentTaskDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sharedViewModel = new ViewModelProvider(requireActivity()).get(WorkerTasksViewModel.class);

        if (getArguments() != null) {
            String taskJson = getArguments().getString("task_json");
            if (taskJson != null) {
                try {
                    task = new Gson().fromJson(taskJson, WorkerTask.class);
                    taskId = task.getTaskId();
                    bindTaskData();
                } catch (Exception e) {
                    Toast.makeText(requireContext(), "Error loading task data", Toast.LENGTH_SHORT).show();
                }
            } else {
                taskId = getArguments().getInt("taskId");
                fetchTaskDetails();
            }
        }

        binding.btnConfirm.setOnClickListener(v -> updateTaskStatus("confirm"));
        binding.btnReject.setOnClickListener(v -> updateTaskStatus("reject"));
        binding.btnArchive.setOnClickListener(v -> updateTaskStatus("archive"));
        
        binding.btnCallClient.setOnClickListener(v -> {
            if (task != null && task.getClientPhoneNumber() != null) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + task.getClientPhoneNumber()));
                startActivity(intent);
            }
        });

        binding.btnViewLocation.setOnClickListener(v -> {
            if (task != null && task.getLatitude() != 0 && task.getLongitude() != 0) {
                sharedViewModel.setFocusLocation(new GeoPoint(task.getLatitude(), task.getLongitude()));
                sharedViewModel.setSelectedTab(1); // Index 1 is Map
                Navigation.findNavController(requireView()).popBackStack();
            } else {
                Toast.makeText(requireContext(), "Location not available", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchTaskDetails() {
        if (binding == null) return;
        binding.progressBar.setVisibility(View.VISIBLE);
        String token = "Bearer " + new TokenManager(requireContext()).getToken();

        WorkerTaskService service = RetrofitClient.getWorkerTaskService(requireContext());
        service.getTaskById(token, taskId).enqueue(new Callback<WorkerTask>() {
            @Override
            public void onResponse(@NonNull Call<WorkerTask> call, @NonNull Response<WorkerTask> response) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    task = response.body();
                    bindTaskData();
                }
            }

            @Override
            public void onFailure(@NonNull Call<WorkerTask> call, @NonNull Throwable t) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);
            }
        });
    }

    private void bindTaskData() {
        if (task == null || binding == null) return;

        binding.tvDescription.setText(task.getDescription() != null ? task.getDescription() : "No description");
        
        String clientName = (task.getClientFirstname() != null ? task.getClientFirstname() : "") + " " + 
                           (task.getClientLastname() != null ? task.getClientLastname() : "");
        binding.tvClientName.setText(clientName.trim().isEmpty() ? "Unknown Client" : clientName);
        
        String phone = task.getClientPhoneNumber();
        if (phone != null && !phone.trim().isEmpty()) {
            binding.tvClientPhone.setText("Phone: " + phone);
            binding.btnCallClient.setVisibility(View.VISIBLE);
        } else {
            binding.tvClientPhone.setText("Phone: Unavailable");
            binding.btnCallClient.setVisibility(View.GONE);
        }

        TaskStatusMapper.StatusConfig config = TaskStatusMapper.getStatusConfig(task.getStatus());
        binding.tvStatus.setText(config.label);
        
        GradientDrawable background = (GradientDrawable) binding.tvStatus.getBackground();
        if (background != null) {
            background.setColor(config.color);
        }

        binding.tvCreatedAt.setText("Created: " + formatTime(task.getCreatedAt()));
        binding.tvConfirmedAt.setText("Confirmed: " + formatTime(task.getConfirmedAt()));
        binding.tvAchievedAt.setText("Achieved: " + formatTime(task.getAchievedAt()));

        updateButtonStates(task.getStatus() != null ? task.getStatus().toUpperCase() : "");
        
        if (task.getLatitude() == 0 && task.getLongitude() == 0) {
            binding.btnViewLocation.setVisibility(View.GONE);
        } else {
            binding.btnViewLocation.setVisibility(View.VISIBLE);
        }
    }

    private String formatTime(String time) {
        if (time == null || time.isEmpty() || time.equals("null") || time.startsWith("2026-01-14T08:53:38")) return "---";
        if (time.length() >= 16) {
            return time.replace("T", " ").substring(0, 16);
        }
        return time;
    }

    private void updateButtonStates(String status) {
        if (binding == null) return;
        binding.btnConfirm.setVisibility(View.GONE);
        binding.btnReject.setVisibility(View.GONE);
        binding.btnArchive.setVisibility(View.GONE);

        if ("PENDING".equals(status)) {
            binding.btnConfirm.setVisibility(View.VISIBLE);
            binding.btnConfirm.setEnabled(true);
            binding.btnReject.setVisibility(View.VISIBLE);
            binding.btnReject.setEnabled(true);
        } 
        else if ("CONFIRMED".equals(status) || "IN_PROGRESS".equals(status)) {
            binding.btnArchive.setVisibility(View.VISIBLE);
            binding.btnArchive.setEnabled(true);
        }
    }

    private void updateTaskStatus(String action) {
        if (binding == null) return;
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnConfirm.setEnabled(false);
        binding.btnReject.setEnabled(false);
        binding.btnArchive.setEnabled(false);

        String token = "Bearer " + new TokenManager(requireContext()).getToken();
        WorkerTaskService service = RetrofitClient.getWorkerTaskService(requireContext());

        Call<ResponseBody> call;
        switch (action) {
            case "confirm": call = service.confirmTask(token, taskId); break;
            case "reject": call = service.rejectTask(token, taskId); break;
            case "archive": call = service.archiveTask(token, taskId); break;
            default: return;
        }

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    Toast.makeText(requireContext(), "Task updated", Toast.LENGTH_SHORT).show();
                    if ("confirm".equals(action)) task.setStatus("CONFIRMED");
                    if ("reject".equals(action)) task.setStatus("REJECTED");
                    if ("archive".equals(action)) task.setStatus("ARCHIVED");
                    bindTaskData();
                } else {
                    updateButtonStates(task.getStatus().toUpperCase());
                    Toast.makeText(requireContext(), "Action failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);
                updateButtonStates(task.getStatus().toUpperCase());
                Toast.makeText(requireContext(), "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
