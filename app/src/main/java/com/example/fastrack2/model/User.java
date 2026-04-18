package com.example.fastrack2.model;

import com.google.gson.annotations.SerializedName;

public class User {

    @SerializedName("first_name")
    public String firstName;

    @SerializedName("last_name")
    public String lastName;

    @SerializedName("email")
    public String email;

    @SerializedName("password")
    public String password;

    @SerializedName("role")
    public String role;
}