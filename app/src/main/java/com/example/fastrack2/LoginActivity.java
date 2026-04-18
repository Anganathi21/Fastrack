package com.example.fastrack2;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.fastrack2.api.ApiService;
import com.example.fastrack2.model.ApiResponse;
import com.example.fastrack2.model.LoginRequest;
import com.example.fastrack2.model.LoginResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin, btnGoToRegister;
    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        prefs = getSharedPreferences("OrderTrackerPrefs", MODE_PRIVATE);

        // If already logged in, skip login screen
        if (prefs.contains("userId")) {
            navigateByRole(prefs.getString("role", "customer"));
            finish();
            return;
        }

        etEmail         = findViewById(R.id.etEmail);
        etPassword      = findViewById(R.id.etPassword);
        btnLogin        = findViewById(R.id.btnLogin);
        btnGoToRegister = findViewById(R.id.btnGoToRegister);

        btnLogin.setOnClickListener(v -> attemptLogin());

        btnGoToRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    private void attemptLogin() {
        String email    = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validate fields
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address");
            etEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return;
        }

        btnLogin.setEnabled(false);

        LoginRequest loginRequest = new LoginRequest(email, password);

        ApiService.ApiClient.getService().loginUser(loginRequest).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                btnLogin.setEnabled(true);
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    LoginResponse data = response.body();

                    // Save user session
                    prefs.edit()
                            .putString("userId",         data.userId)
                            .putString("userName",       data.firstName + " " + data.lastName)
                            .putString("email",          data.email)
                            .putString("role",           data.role)
                            .putString("restaurantId",   data.restaurantId)
                            .putString("restaurantName", data.restaurantName)
                            .apply();

                    navigateByRole(data.role);
                    finish();
                } else {
                    Toast.makeText(LoginActivity.this,
                            "Invalid email or password",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                btnLogin.setEnabled(true);
                Toast.makeText(LoginActivity.this,
                        "Network error: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void navigateByRole(String role) {
        if (role.equals("staff")) {
            startActivity(new Intent(this, com.example.fastrack2.StaffDashboardActivity.class));
        } else {
            startActivity(new Intent(this, com.example.fastrack2.CustomerDashboardActivity.class));
        }
    }
}