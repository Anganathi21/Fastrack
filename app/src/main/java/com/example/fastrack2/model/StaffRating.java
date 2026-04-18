package com.example.fastrack2.model;

import com.google.gson.annotations.SerializedName;

public class StaffRating {

    @SerializedName("staff_id")
    public String staffId;

    @SerializedName("average_rating")
    public double averageRating; // -1 if no ratings yet
}