package com.example.fastrack2.api;

import com.example.fastrack2.model.ApiResponse;
import com.example.fastrack2.model.LoginRequest;
import com.example.fastrack2.model.LoginResponse;
import com.example.fastrack2.model.Order;
import com.example.fastrack2.model.RatingUpdate;
import com.example.fastrack2.model.RestaurantRating;
import com.example.fastrack2.model.StaffRating;
import com.example.fastrack2.model.StatusUpdate;
import com.example.fastrack2.model.User;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {

    // Auth
    @POST("auth/register")
    Call<ApiResponse> registerUser(@Body User user);

    @POST("auth/login")
    Call<LoginResponse> loginUser(@Body LoginRequest loginRequest);

    // Orders
    @POST("orders")
    Call<ApiResponse> createOrder(@Body Order order);

    @GET("orders/staff/{staffId}")
    Call<List<Order>> getOrdersByStaff(@Path("staffId") String staffId);

    @GET("orders/customer/{customerName}")
    Call<List<Order>> getOrdersByCustomer(@Path("customerName") String customerName);

    @PUT("orders/{orderId}/status")
    Call<ApiResponse> updateOrderStatus(@Path("orderId") int orderId, @Body StatusUpdate statusUpdate);

    @PUT("orders/{orderId}/rating")
    Call<ApiResponse> updateOrderRating(@Path("orderId") int orderId, @Body RatingUpdate ratingUpdate);

    // Ratings
    @GET("ratings/staff/{staffId}")
    Call<StaffRating> getStaffAverageRating(@Path("staffId") String staffId);

    @GET("ratings/restaurants")
    Call<List<RestaurantRating>> getRestaurantRatings();
}