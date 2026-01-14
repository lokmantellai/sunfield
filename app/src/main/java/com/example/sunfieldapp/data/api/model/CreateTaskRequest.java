package com.example.sunfieldapp.data.api.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class CreateTaskRequest {
    @SerializedName("description")
    private String description;

    @SerializedName("workerId")
    private Integer workerId;

    @SerializedName("productIds")
    private List<Integer> productIds;

    public CreateTaskRequest(String description, Integer workerId, List<Integer> productIds) {
        this.description = description;
        this.workerId = workerId;
        this.productIds = productIds;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getWorkerId() {
        return workerId;
    }

    public void setWorkerId(Integer workerId) {
        this.workerId = workerId;
    }

    public List<Integer> getProductIds() {
        return productIds;
    }

    public void setProductIds(List<Integer> productIds) {
        this.productIds = productIds;
    }
}
