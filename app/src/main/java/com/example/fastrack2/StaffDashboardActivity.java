package com.example.fastrack2;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class StaffDashboardActivity extends AppCompatActivity {

    TextView tvStaffWelcome, tvAvgRating;
    Button btnLogout, btnAddOrder;
    RecyclerView rvStaffOrders;
    StaffOrderAdapter adapter;
    OrderDatabase db;
    SharedPreferences prefs;
    String staffId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_dashboard);

        prefs = getSharedPreferences("OrderTrackerPrefs", MODE_PRIVATE);
        staffId = prefs.getString("userId", "staff_1");

        db = new OrderDatabase(this);

        tvStaffWelcome = findViewById(R.id.tvStaffWelcome);
        tvAvgRating = findViewById(R.id.tvAvgRating);
        btnLogout = findViewById(R.id.btnLogout);
        btnAddOrder = findViewById(R.id.btnAddOrder);
        rvStaffOrders = findViewById(R.id.rvStaffOrders);

        tvStaffWelcome.setText("Welcome, " + prefs.getString("userName", "Staff"));

        rvStaffOrders.setLayoutManager(new LinearLayoutManager(this));

        loadOrders();

        btnAddOrder.setOnClickListener(v -> {
            startActivity(new Intent(this, AddOrderActivity.class));
        });

        btnLogout.setOnClickListener(v -> logout());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadOrders();
    }

    private void loadOrders() {
        List<Order> orders = db.getOrdersByStaff(staffId);
        adapter = new StaffOrderAdapter(this, orders, db, this::updateAvgRating);
        rvStaffOrders.setAdapter(adapter);
        updateAvgRating();
    }

    private void updateAvgRating() {
        double avg = db.getAverageRatingForStaff(staffId);
        if (avg < 0) {
            tvAvgRating.setText("Avg rating: –");
        } else {
            tvAvgRating.setText(String.format("Avg rating: %.0f%%", avg * 100));
        }
    }

    private void logout() {
        prefs.edit().clear().apply();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}