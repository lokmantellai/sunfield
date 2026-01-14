package com.example.sunfieldapp.ui.main.client.tasks;

import android.graphics.Color;

public class TaskStatusMapper {

    public static class StatusConfig {
        public final int color;
        public final String label;

        public StatusConfig(int color, String label) {
            this.color = color;
            this.label = label;
        }
    }

    public static StatusConfig getStatusConfig(String status) {
        if (status == null) return new StatusConfig(Color.GRAY, "Unknown");

        switch (status.toUpperCase()) {
            case "PENDING":
                return new StatusConfig(Color.GRAY, "Pending");
            case "CONFIRMED":
                return new StatusConfig(Color.BLUE, "Confirmed");
            case "IN_PROGRESS":
                return new StatusConfig(Color.parseColor("#FFA500"), "In Progress"); // Orange
            case "COMPLETED":
                return new StatusConfig(Color.parseColor("#008000"), "Completed"); // Green
            case "REJECTED":
                return new StatusConfig(Color.RED, "Rejected");
            case "CANCELLED":
                return new StatusConfig(Color.DKGRAY, "Cancelled");
            case "ARCHIVED":
                return new StatusConfig(Color.LTGRAY, "Archived");
            default:
                return new StatusConfig(Color.GRAY, status);
        }
    }
}
