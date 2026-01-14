package com.example.sunfieldapp.data.api.model;

import com.google.gson.annotations.SerializedName;

public class WorkerTask {
    @SerializedName("taskId")
    private int taskId;

    @SerializedName("description")
    private String description;

    @SerializedName("status")
    private String status;

    @SerializedName("createdAt")
    private String createdAt;

    @SerializedName("confirmedAt")
    private String confirmedAt;

    @SerializedName("achievedAt")
    private String achievedAt;

    @SerializedName("clientId")
    private int clientId;

    @SerializedName("clientFirstname")
    private String clientFirstname;

    @SerializedName("clientLastname")
    private String clientLastname;

    @SerializedName("clientPhoneNumber")
    private String clientPhoneNumber;

    @SerializedName("latitude")
    private double latitude;

    @SerializedName("longitude")
    private double longitude;

    @SerializedName("workerId")
    private int workerId;

    @SerializedName("workerFirstname")
    private String workerFirstname;

    @SerializedName("workerLastname")
    private String workerLastname;

    public WorkerTask() {
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getConfirmedAt() {
        return confirmedAt;
    }

    public void setConfirmedAt(String confirmedAt) {
        this.confirmedAt = confirmedAt;
    }

    public String getAchievedAt() {
        return achievedAt;
    }

    public void setAchievedAt(String achievedAt) {
        this.achievedAt = achievedAt;
    }

    public int getClientId() {
        return clientId;
    }

    public void setClientId(int clientId) {
        this.clientId = clientId;
    }

    public String getClientFirstname() {
        return clientFirstname;
    }

    public void setClientFirstname(String clientFirstname) {
        this.clientFirstname = clientFirstname;
    }

    public String getClientLastname() {
        return clientLastname;
    }

    public void setClientLastname(String clientLastname) {
        this.clientLastname = clientLastname;
    }

    public String getClientPhoneNumber() {
        return clientPhoneNumber;
    }

    public void setClientPhoneNumber(String clientPhoneNumber) {
        this.clientPhoneNumber = clientPhoneNumber;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public int getWorkerId() {
        return workerId;
    }

    public void setWorkerId(int workerId) {
        this.workerId = workerId;
    }

    public String getWorkerFirstname() {
        return workerFirstname;
    }

    public void setWorkerFirstname(String workerFirstname) {
        this.workerFirstname = workerFirstname;
    }

    public String getWorkerLastname() {
        return workerLastname;
    }

    public void setWorkerLastname(String workerLastname) {
        this.workerLastname = workerLastname;
    }
}
