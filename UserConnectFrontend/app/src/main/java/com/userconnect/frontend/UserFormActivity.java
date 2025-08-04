package com.userconnect.frontend;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.userconnect.frontend.api.ApiService;
import com.userconnect.frontend.api.RetrofitClient;
import com.userconnect.frontend.model.User;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserFormActivity extends AppCompatActivity {

    private static final String TAG = "UserFormActivity";
    private EditText nameEditText;
    private EditText emailEditText;
    private EditText phoneEditText;
    private Button saveButton;
    private Long userId = null; // Used to store the user ID for updates

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_form);

        nameEditText = findViewById(R.id.nameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        saveButton = findViewById(R.id.saveButton);

        // Check if an ID was passed in the Intent (for updates)
        if (getIntent().hasExtra("USER_ID")) {
            userId = getIntent().getLongExtra("USER_ID", -1L);
            saveButton.setText("Update User");
            fetchUserDetails(userId);
        } else {
            // No ID means it's a new user
            saveButton.setText("Add User");
        }

        saveButton.setOnClickListener(v -> saveUser());
    }

    private void fetchUserDetails(Long id) {
        ApiService apiService = RetrofitClient.getApiService();
        apiService.getUserById(id).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();
                    nameEditText.setText(user.getName());
                    emailEditText.setText(user.getEmail());
                    phoneEditText.setText(user.getPhone());
                } else {
                    Toast.makeText(UserFormActivity.this, "Failed to fetch user details", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Toast.makeText(UserFormActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveUser() {
        String name = nameEditText.getText().toString();
        String email = emailEditText.getText().toString();
        String phone = phoneEditText.getText().toString();

        ApiService apiService = RetrofitClient.getApiService();
        Call<User> call;

        // Check if we are adding a new user or updating an existing one
        if (userId == null) {
            // This is an ADD operation (POST)
            User newUser = new User(name, email, phone);
            call = apiService.createUser(newUser);
        } else {
            // This is an UPDATE operation (PUT)
            User updatedUser = new User(userId, name, email, phone);
            call = apiService.updateUser(userId, updatedUser);
        }

        call.enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(UserFormActivity.this, "User saved successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Log.e(TAG, "Save failed: " + response.code());
                    Toast.makeText(UserFormActivity.this, "Save failed: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Log.e(TAG, "Save failed: " + t.getMessage(), t);
                Toast.makeText(UserFormActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}