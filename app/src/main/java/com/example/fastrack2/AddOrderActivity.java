package com.example.fastrack2;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.fastrack2.api.ApiClient;
import com.example.fastrack2.model.ApiResponse;
import com.example.fastrack2.model.Order;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddOrderActivity extends AppCompatActivity {

    EditText etCustomerName;
    TextView tvStaffName, tvRestaurantName;
    Button btnSubmitOrder, btnCancel;
    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_order);

        prefs = getSharedPreferences("OrderTrackerPrefs", MODE_PRIVATE);

        etCustomerName = findViewById(R.id.etCustomerName);
        tvStaffName = findViewById(R.id.tvStaffName);
        tvRestaurantName = findViewById(R.id.tvRestaurantName);
        btnSubmitOrder = findViewById(R.id.btnSubmitOrder);
        btnCancel = findViewById(R.id.btnCancel);

        tvStaffName.setText(prefs.getString("userName", "Staff"));
        tvRestaurantName.setText(prefs.getString("restaurantName", "Restaurant"));

        btnSubmitOrder.setOnClickListener(v -> submitOrder());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void submitOrder() {
        String customerName = etCustomerName.getText().toString().trim();

        if (TextUtils.isEmpty(customerName)) {
            etCustomerName.setError("Please enter a customer name");
            return;
        }

        Order order = new Order();
        order.customerName = customerName;
        order.staffId = prefs.getString("userId", "");
        order.staffName = prefs.getString("userName", "");
        order.restaurantId = prefs.getString("restaurantId", "");
        order.restaurantName = prefs.getString("restaurantName", "");
        order.status = "Pending";
        order.createdAt = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                .format(new Date());
        order.rating = -1;

        btnSubmitOrder.setEnabled(false);

        ApiClient.getService().createOrder(order).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                btnSubmitOrder.setEnabled(true);
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    Toast.makeText(AddOrderActivity.this,
                            "Order added successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(AddOrderActivity.this,
                            "Failed to add order", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                btnSubmitOrder.setEnabled(true);
                Toast.makeText(AddOrderActivity.this,
                        "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}