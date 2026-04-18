package com.example.fastrack2;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fastrack2.R;
import com.example.fastrack2.api.ApiClient;
import com.example.fastrack2.model.ApiResponse;
import com.example.fastrack2.model.Order;
import com.example.fastrack2.model.StatusUpdate;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StaffOrderAdapter extends RecyclerView.Adapter<StaffOrderAdapter.ViewHolder> {

    Context context;
    List<Order> orders;
    Runnable onStatusChanged;
    String[] statuses = {"Pending", "Ready", "Collected"};

    public StaffOrderAdapter(Context context, List<Order> orders, Runnable onStatusChanged) {
        this.context = context;
        this.orders = orders;
        this.onStatusChanged = onStatusChanged;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order_staff, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orders.get(position);

        holder.tvCustomerName.setText(order.customerName);
        holder.tvOrderTime.setText(order.createdAt);

        if (order.rating == 1) {
            holder.tvRatingDisplay.setText("👍");
        } else if (order.rating == 0) {
            holder.tvRatingDisplay.setText("👎");
        } else {
            holder.tvRatingDisplay.setText("Not rated");
        }

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                context, android.R.layout.simple_spinner_item, statuses);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        holder.spinnerStatus.setAdapter(spinnerAdapter);

        int statusIndex = 0;
        for (int i = 0; i < statuses.length; i++) {
            if (statuses[i].equals(order.status)) {
                statusIndex = i;
                break;
            }
        }
        holder.spinnerStatus.setSelection(statusIndex, false);

        holder.spinnerStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                String newStatus = statuses[pos];
                if (!newStatus.equals(order.status)) {
                    order.status = newStatus;
                    ApiClient.getService()
                            .updateOrderStatus(order.id, new StatusUpdate(newStatus))
                            .enqueue(new Callback<ApiResponse>() {
                                @Override
                                public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                                    if (response.isSuccessful()) {
                                        onStatusChanged.run();
                                    }
                                }

                                @Override
                                public void onFailure(Call<ApiResponse> call, Throwable t) {
                                    Toast.makeText(context,
                                            "Failed to update status", Toast.LENGTH_SHORT).show();
                                }
                            });
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCustomerName, tvOrderTime, tvRatingDisplay;
        Spinner spinnerStatus;

        ViewHolder(View itemView) {
            super(itemView);
            tvCustomerName = itemView.findViewById(R.id.tvCustomerName);
            tvOrderTime = itemView.findViewById(R.id.tvOrderTime);
            tvRatingDisplay = itemView.findViewById(R.id.tvRatingDisplay);
            spinnerStatus = itemView.findViewById(R.id.spinnerStatus);
        }
    }
}