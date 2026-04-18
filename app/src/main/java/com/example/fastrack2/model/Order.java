package com.example.fastrack2.model;

import com.google.gson.annotations.SerializedName;

public class Order {

    @SerializedName("id")
    public int id;

    @SerializedName("customer_name")
    public String customerName;

    @SerializedName("staff_id")
    public String staffId;

    @SerializedName("staff_name")
    public String staffName;

    @SerializedName("restaurant_id")
    public String restaurantId;

    @SerializedName("restaurant_name")
    public String restaurantName;

    @SerializedName("status")
    public String status;

    @SerializedName("created_at")
    public String createdAt;

    @SerializedName("rating")
    public int rating; // 1 = thumbs up, 0 = thumbs down, -1 = not rated
}