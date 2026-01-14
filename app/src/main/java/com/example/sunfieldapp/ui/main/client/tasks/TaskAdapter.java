package com.example.sunfieldapp.ui.main.client.tasks;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sunfieldapp.R;
import com.example.sunfieldapp.data.api.model.Task;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private List<Task> tasks = new ArrayList<>();

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = tasks.get(position);
        holder.bind(task);
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvDescription;
        TextView tvStatus;
        TextView tvDate;
        TextView tvWorker;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvWorker = itemView.findViewById(R.id.tvWorker);
        }

        public void bind(Task task) {
            tvDescription.setText(task.getDescription());
            
            // Status Mapping
            TaskStatusMapper.StatusConfig config = TaskStatusMapper.getStatusConfig(task.getStatus());
            tvStatus.setText(config.label);
            
            // Set background tint dynamically
            GradientDrawable background = (GradientDrawable) tvStatus.getBackground();
            if (background != null) {
                background.setColor(config.color);
            } else {
                tvStatus.setBackgroundColor(config.color);
            }

            // Date
            if (task.getCreatedAt() != null) {
                 // Simple formatting logic since LocalDateTime requires api level 26 or ThreeTenABP usually
                 // For now relying on default toString() or a simple substring if it's standard ISO
                 tvDate.setText(task.getCreatedAt().toString().replace("T", " ").substring(0, 16));
            } else {
                tvDate.setText("Date: N/A");
            }

            // Worker
            if (task.getWorkerFirstname() != null && !task.getWorkerFirstname().isEmpty()) {
                tvWorker.setText("Assigned to: " + task.getWorkerFirstname() + " " + task.getWorkerLastname());
            } else {
                tvWorker.setText("Not assigned");
            }
        }
    }
}
