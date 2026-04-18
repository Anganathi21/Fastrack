package com.example.fastrack2.model;

import com.google.gson.annotations.SerializedName;

public class ApiResponse {

    @SerializedName("success")
    public boolean success;

    @SerializedName("message")
    public String message;
}