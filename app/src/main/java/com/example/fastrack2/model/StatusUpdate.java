package com.example.fastrack2.model;

import com.google.gson.annotations.SerializedName;

public class StatusUpdate {

    @SerializedName("status")
    public String status;

    public StatusUpdate(String status) {
        this.status = status;
    }
}