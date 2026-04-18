package com.example.fastrack2.model;

import com.google.gson.annotations.SerializedName;

public class LoginResponse {

    @SerializedName("success")
    public boolean success;

    @SerializedName("user_id")
    public String userId;

    @SerializedName("first_name")
    public String firstName;

    @SerializedName("last_name")
    public String lastName;

    @SerializedName("email")
    public String email;

    @SerializedName("role")
    public String role;

    @SerializedName("restaurant_id")
    public String restaurantId;

    @SerializedName("restaurant_name")
    public String restaurantName;
}