package com.example.sunfieldapp.data.api.model;

import com.google.gson.annotations.SerializedName;

public class Product {
    @SerializedName("productId")
    private int productId;

    @SerializedName("serialNumber")
    private String serialNumber;

    @SerializedName("name")
    private String name;

    @SerializedName("description")
    private String description;

    @SerializedName("image")
    private String image;

    @SerializedName("price")
    private double price;

    @SerializedName("sellerId")
    private int sellerId;

    @SerializedName("sellerFirstname")
    private String sellerFirstname;

    @SerializedName("sellerLastname")
    private String sellerLastname;

    @SerializedName("sellerPhoneNumber")
    private String sellerPhoneNumber;

    @SerializedName("sellerLatitude")
    private double sellerLatitude;

    @SerializedName("sellerLongitude")
    private double sellerLongitude;

    public int getProductId() {
        return productId;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getImage() {
        return image;
    }

    public double getPrice() {
        return price;
    }

    public int getSellerId() {
        return sellerId;
    }

    public String getSellerFirstname() {
        return sellerFirstname;
    }

    public String getSellerLastname() {
        return sellerLastname;
    }

    public String getSellerPhoneNumber() {
        return sellerPhoneNumber;
    }

    public double getSellerLatitude() {
        return sellerLatitude;
    }

    public double getSellerLongitude() {
        return sellerLongitude;
    }
}
