package com.example.fastrack2.model;

import com.google.gson.annotations.SerializedName;

public class RestaurantRating {

    @SerializedName("restaurant_id")
    public String restaurantId;

    @SerializedName("restaurant_name")
    public String restaurantName;

    @SerializedName("average_rating")
    public double averageRating; // -1 if no ratings yet
}