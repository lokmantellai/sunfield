package com.example.sunfieldapp.ui.main.client.tasks;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sunfieldapp.R;
import com.example.sunfieldapp.data.api.model.Worker;
import com.example.sunfieldapp.utils.ColorUtils;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class WorkerAdapter extends RecyclerView.Adapter<WorkerAdapter.WorkerViewHolder> {

    private List<Worker> workers = new ArrayList<>();
    private int selectedWorkerId = -1;
    private int selectedPosition = -1;

    public void setWorkers(List<Worker> workers) {
        this.workers = workers;
        notifyDataSetChanged();
    }

    public int getSelectedWorkerId() {
        return selectedWorkerId;
    }

    @NonNull
    @Override
    public WorkerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_worker_selectable, parent, false);
        return new WorkerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WorkerViewHolder holder, int position) {
        Worker worker = workers.get(position);
        holder.bind(worker, position == selectedPosition);
    }

    @Override
    public int getItemCount() {
        return workers.size();
    }

    class WorkerViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView card;
        RadioButton radioButton;
        TextView tvName, tvEmail;

        public WorkerViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.workerCard);
            radioButton = itemView.findViewById(R.id.radioButton);
            tvName = itemView.findViewById(R.id.tvWorkerName);
            tvEmail = itemView.findViewById(R.id.tvWorkerEmail);
        }

        public void bind(Worker worker, boolean isSelected) {
            tvName.setText(worker.getFirstname() + " " + worker.getLastname());
            tvEmail.setText(worker.getEmail());
            radioButton.setChecked(isSelected);
            
            if (isSelected) {
                card.setStrokeWidth(4);
                // Use the standard R.attr.colorPrimary
                card.setStrokeColor(ColorUtils.getThemeColor(itemView.getContext(), androidx.appcompat.R.attr.colorPrimary));
            } else {
                card.setStrokeWidth(0);
            }

            itemView.setOnClickListener(v -> {
                int previousPosition = selectedPosition;
                selectedPosition = getAdapterPosition();
                selectedWorkerId = worker.getWorkerId();
                notifyItemChanged(previousPosition);
                notifyItemChanged(selectedPosition);
            });
        }
    }
}
