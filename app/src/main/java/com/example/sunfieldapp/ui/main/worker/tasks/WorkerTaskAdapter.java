package com.example.sunfieldapp.ui.main.worker.tasks;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sunfieldapp.R;
import com.example.sunfieldapp.data.api.model.WorkerTask;
import com.example.sunfieldapp.ui.main.client.tasks.TaskStatusMapper;

import java.util.ArrayList;
import java.util.List;

public class WorkerTaskAdapter extends RecyclerView.Adapter<WorkerTaskAdapter.TaskViewHolder> {

    private List<WorkerTask> tasks = new ArrayList<>();
    private final OnTaskClickListener listener;

    public interface OnTaskClickListener {
        void onTaskClick(int taskId);
    }

    public WorkerTaskAdapter(OnTaskClickListener listener) {
        this.listener = listener;
    }

    public void setTasks(List<WorkerTask> tasks) {
        this.tasks = tasks;
        notifyDataSetChanged();
    }

    public List<WorkerTask> getTasks() {
        return tasks;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        WorkerTask task = tasks.get(position);
        holder.bind(task, listener);
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvDescription, tvStatus, tvClientName;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            // Reusing item_task from client but adapting for worker
            // We'll reuse the tvWorker field to show client name instead
            tvClientName = itemView.findViewById(R.id.tvWorker);
        }

        public void bind(WorkerTask task, OnTaskClickListener listener) {
            tvDescription.setText(task.getDescription());
            tvClientName.setText("Client: " + task.getClientFirstname() + " " + task.getClientLastname());
            
            TaskStatusMapper.StatusConfig config = TaskStatusMapper.getStatusConfig(task.getStatus());
            tvStatus.setText(config.label);
            tvStatus.setBackgroundColor(config.color);

            itemView.setOnClickListener(v -> listener.onTaskClick(task.getTaskId()));
        }
    }
}
