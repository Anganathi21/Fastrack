package com.example.fastrack2;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.fastrack2.api.ApiClient;
import com.example.fastrack2.model.Order;
import com.example.fastrack2.model.RestaurantRating;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CustomerDashboardActivity extends AppCompatActivity {

    TextView tvCustomerWelcome;
    Button btnLogout;
    RecyclerView rvCustomerOrders;
    CustomerOrderAdapter adapter;
    SharedPreferences prefs;
    String customerName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_dashboard);

        prefs = getSharedPreferences("OrderTrackerPrefs", MODE_PRIVATE);
        customerName = prefs.getString("userName", "Customer");

        tvCustomerWelcome = findViewById(R.id.tvCustomerWelcome);
        btnLogout = findViewById(R.id.btnLogout);
        rvCustomerOrders = findViewById(R.id.rvCustomerOrders);

        tvCustomerWelcome.setText("Hello, " + customerName);
        rvCustomerOrders.setLayoutManager(new LinearLayoutManager(this));

        loadOrders();

        btnLogout.setOnClickListener(v -> logout());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadOrders();
    }

    private void loadOrders() {
        ApiClient.getService().getOrdersByCustomer(customerName).enqueue(new Callback<List<Order>>() {
            @Override
            public void onResponse(Call<List<Order>> call, Response<List<Order>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter = new CustomerOrderAdapter(
                            CustomerDashboardActivity.this,
                            response.body());
                    rvCustomerOrders.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<List<Order>> call, Throwable t) {
                Toast.makeText(CustomerDashboardActivity.this,
                        "Failed to load orders: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_customer, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_my_orders) {
            rvCustomerOrders.smoothScrollToPosition(0);
            return true;
        } else if (id == R.id.action_restaurants) {
            loadRestaurantRatings();
            return true;
        } else if (id == R.id.action_logout) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void loadRestaurantRatings() {
        ApiClient.getService().getRestaurantRatings().enqueue(new Callback<List<RestaurantRating>>() {
            @Override
            public void onResponse(Call<List<RestaurantRating>> call, Response<List<RestaurantRating>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    StringBuilder sb = new StringBuilder();
                    for (RestaurantRating r : response.body()) {
                        sb.append(r.restaurantName).append(": ");
                        if (r.averageRating < 0) {
                            sb.append("No ratings yet");
                        } else {
                            sb.append(String.format("%.0f%% positive", r.averageRating * 100));
                        }
                        sb.append("\n");
                    }
                    new android.app.AlertDialog.Builder(CustomerDashboardActivity.this)
                            .setTitle("Restaurant Ratings")
                            .setMessage(sb.toString())
                            .setPositiveButton("OK", null)
                            .show();
                }
            }

            @Override
            public void onFailure(Call<List<RestaurantRating>> call, Throwable t) {
                Toast.makeText(CustomerDashboardActivity.this,
                        "Failed to load ratings: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void logout() {
        prefs.edit().clear().apply();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
    private void updateStatCounters(List<Order> orders) {
        int pending   = 0;
        int ready     = 0;
        int collected = 0;

        for (Order order : orders) {
            switch (order.status) {
                case "Pending":   pending++;   break;
                case "Ready":     ready++;     break;
                case "Collected": collected++; break;
            }
        }

        ((TextView) findViewById(R.id.tvPendingCount)).setText(String.valueOf(pending));
        ((TextView) findViewById(R.id.tvReadyCount)).setText(String.valueOf(ready));
        ((TextView) findViewById(R.id.tvCollectedCount)).setText(String.valueOf(collected));
    }
}