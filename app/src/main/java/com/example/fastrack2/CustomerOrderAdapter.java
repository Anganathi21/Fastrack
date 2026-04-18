package com.example.fastrack2;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fastrack2.R;
import com.example.fastrack2.api.ApiClient;
import com.example.fastrack2.model.ApiResponse;
import com.example.fastrack2.model.Order;
import com.example.fastrack2.model.RatingUpdate;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CustomerOrderAdapter extends RecyclerView.Adapter<CustomerOrderAdapter.ViewHolder> {

    Context context;
    List<Order> orders;

    public CustomerOrderAdapter(Context context, List<Order> orders) {
        this.context = context;
        this.orders = orders;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order_customer, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orders.get(position);

        holder.tvRestaurantName.setText(order.restaurantName);
        holder.tvOrderTime.setText(order.createdAt);

        applyStatusBadge(holder.tvOrderStatus, order.status);
        applyRatingButtons(holder, order);
    }

    private void applyStatusBadge(TextView tvStatus, String status) {
        tvStatus.setText(status);
        switch (status) {
            case "Ready":
                tvStatus.setBackgroundResource(R.drawable.bg_status_ready);
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_ready_text));
                break;
            case "Collected":
                tvStatus.setBackgroundResource(R.drawable.bg_status_collected);
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_collected_text));
                break;
            default:
                tvStatus.setBackgroundResource(R.drawable.bg_status_pending);
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_pending_text));
                break;
        }
    }

    private void applyRatingButtons(ViewHolder holder, Order order) {
        updateRatingUI(holder, order.rating);

        holder.btnThumbUp.setOnClickListener(v -> {
            order.rating = 1;
            updateRatingUI(holder, 1);
            ApiClient.getService()
                    .updateOrderRating(order.id, new RatingUpdate(1))
                    .enqueue(new Callback<ApiResponse>() {
                        @Override
                        public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                            if (!response.isSuccessful()) {
                                Toast.makeText(context, "Failed to save rating", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<ApiResponse> call, Throwable t) {
                            Toast.makeText(context, "Network error", Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        holder.btnThumbDown.setOnClickListener(v -> {
            order.rating = 0;
            updateRatingUI(holder, 0);
            ApiClient.getService()
                    .updateOrderRating(order.id, new RatingUpdate(0))
                    .enqueue(new Callback<ApiResponse>() {
                        @Override
                        public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                            if (!response.isSuccessful()) {
                                Toast.makeText(context, "Failed to save rating", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<ApiResponse> call, Throwable t) {
                            Toast.makeText(context, "Network error", Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }

    private void updateRatingUI(ViewHolder holder, int rating) {
        if (rating == 1) {
            holder.btnThumbUp.setBackgroundResource(R.drawable.bg_rating_btn_active_up);
            holder.btnThumbDown.setBackgroundResource(R.drawable.bg_rating_btn);
        } else if (rating == 0) {
            holder.btnThumbDown.setBackgroundResource(R.drawable.bg_rating_btn_active_down);
            holder.btnThumbUp.setBackgroundResource(R.drawable.bg_rating_btn);
        } else {
            holder.btnThumbUp.setBackgroundResource(R.drawable.bg_rating_btn);
            holder.btnThumbDown.setBackgroundResource(R.drawable.bg_rating_btn);
        }
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRestaurantName, tvOrderTime, tvOrderStatus;
        ImageButton btnThumbUp, btnThumbDown;

        ViewHolder(View itemView) {
            super(itemView);
            tvRestaurantName = itemView.findViewById(R.id.tvRestaurantName);
            tvOrderTime = itemView.findViewById(R.id.tvOrderTime);
            tvOrderStatus = itemView.findViewById(R.id.tvOrderStatus);
            btnThumbUp = itemView.findViewById(R.id.btnThumbUp);
            btnThumbDown = itemView.findViewById(R.id.btnThumbDown);
        }
    }
}