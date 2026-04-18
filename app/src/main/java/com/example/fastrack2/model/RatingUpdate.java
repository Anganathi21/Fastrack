package com.example.fastrack2.model;

import com.google.gson.annotations.SerializedName;

public class RatingUpdate {

    @SerializedName("rating")
    public int rating;

    public RatingUpdate(int rating) {
        this.rating = rating;
    }
}