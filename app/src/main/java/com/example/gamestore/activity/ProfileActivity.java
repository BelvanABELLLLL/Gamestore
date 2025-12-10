package com.example.gamestore.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.gamestore.DatabaseHelper;
import com.example.gamestore.R;
import com.example.gamestore.model.User;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvUsername, tvEmail, tvRole, tvGamesCount;
    private Button btnBack, btnChangePassword, btnEditProfile;
    private DatabaseHelper databaseHelper;
    private String currentUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        initViews();
        databaseHelper = new DatabaseHelper(this);

        // Get current user from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        currentUsername = prefs.getString("username", "");

        loadUserData();

        btnBack.setOnClickListener(v -> finish());

        btnChangePassword.setOnClickListener(v -> {
            // Implement change password logic
            Toast.makeText(this, "Change password feature coming soon!", Toast.LENGTH_SHORT).show();
        });

        btnEditProfile.setOnClickListener(v -> {
            // Implement edit profile logic
            Toast.makeText(this, "Edit profile feature coming soon!", Toast.LENGTH_SHORT).show();
        });
    }

    private void initViews() {
        tvUsername = findViewById(R.id.tvUsername);
        tvEmail = findViewById(R.id.tvEmail);
        tvRole = findViewById(R.id.tvRole);
        tvGamesCount = findViewById(R.id.tvGamesCount);
        btnBack = findViewById(R.id.btnBack);
        btnChangePassword = findViewById(R.id.btnChangePassword);
        btnEditProfile = findViewById(R.id.btnEditProfile);
    }

    private void loadUserData() {
        if (!currentUsername.isEmpty()) {
            User user = databaseHelper.getUserByUsername(currentUsername);
            if (user != null) {
                tvUsername.setText(user.getUsername());
                tvEmail.setText(user.getEmail());
                tvRole.setText("Role: " + user.getRole());

                // Count games created by this user
                int userId = databaseHelper.getUserIdByUsername(currentUsername);
                int gamesCount = databaseHelper.getGamesByUser(userId).size();
                tvGamesCount.setText("Games Added: " + gamesCount);
            } else {
                Toast.makeText(this, "User data not found", Toast.LENGTH_SHORT).show();
                finish();
            }
        } else {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}