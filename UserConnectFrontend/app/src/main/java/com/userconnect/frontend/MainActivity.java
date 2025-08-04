package com.userconnect.frontend;

// Correct the imports here
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

// This import is now correct
import com.userconnect.frontend.adapter.UserAdapter;
// This import is now correct
import com.userconnect.frontend.api.ApiService;
import com.userconnect.frontend.api.RetrofitClient;
// This import is now correct
import com.userconnect.frontend.model.User;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// The class signature should look like this
public class MainActivity extends AppCompatActivity implements UserAdapter.OnItemClickListener {

    private static final String TAG = "MainActivity";
    private RecyclerView recyclerView;
    private UserAdapter userAdapter;
    private FloatingActionButton addButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        addButton = findViewById(R.id.addButton);
        addButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, UserFormActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchUsers();
    }

    private void fetchUsers() {
        ApiService apiService = RetrofitClient.getApiService();
        apiService.getAllUsers().enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    userAdapter = new UserAdapter(response.body(), MainActivity.this);
                    recyclerView.setAdapter(userAdapter);
                } else {
                    Log.e(TAG, "Failed to fetch users: " + response.code());
                    Toast.makeText(MainActivity.this, "Failed to fetch users", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
                Log.e(TAG, "Failed to fetch users: " + t.getMessage(), t);
                Toast.makeText(MainActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onItemClick(User user) {
        Intent intent = new Intent(MainActivity.this, UserFormActivity.class);
        intent.putExtra("USER_ID", user.getId());
        startActivity(intent);
    }
}