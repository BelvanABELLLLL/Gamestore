package com.example.gamestore.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.gamestore.DatabaseHelper;
import com.example.gamestore.R;
import com.example.gamestore.adapter.GameImageAdapter;
import com.example.gamestore.model.Game;
import java.io.File;
import java.util.List;

public class GameDetailActivity extends AppCompatActivity {

    private ImageView ivThumbnail;
    private TextView tvTitle, tvGenre, tvPrice, tvDescription;
    private Button btnEdit, btnDelete, btnBack;
    private RecyclerView recyclerViewImages;
    private GameImageAdapter imageAdapter;
    private DatabaseHelper databaseHelper;
    private Game currentGame;
    private int gameId;
    private String userRole; // TAMBAH INI

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_detail);

        initViews();
        databaseHelper = new DatabaseHelper(this);

        // Get user role dari SharedPreferences
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        userRole = prefs.getString("role", "user"); // TAMBAH INI

        // Get game ID from intent
        gameId = getIntent().getIntExtra("GAME_ID", -1);
        if (gameId == -1) {
            Toast.makeText(this, "Game not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadGameData();
        setupImageRecyclerView();

        // SEMBUNYIKAN TOMBOL EDIT/DELETE UNTUK USER BIASA
        if ("user".equals(userRole)) {
            btnEdit.setVisibility(View.GONE);
            btnDelete.setVisibility(View.GONE);
        }

        btnBack.setOnClickListener(v -> finish());

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(GameDetailActivity.this, AddEditGameActivity.class);
            intent.putExtra("GAME_ID", gameId);
            startActivity(intent);
        });

        btnDelete.setOnClickListener(v -> deleteGame());
    }

    private void initViews() {
        ivThumbnail = findViewById(R.id.ivThumbnail);
        tvTitle = findViewById(R.id.tvTitle);
        tvGenre = findViewById(R.id.tvGenre);
        tvPrice = findViewById(R.id.tvPrice);
        tvDescription = findViewById(R.id.tvDescription);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnBack = findViewById(R.id.btnBack);
        recyclerViewImages = findViewById(R.id.recyclerViewImages);
    }

    private void loadGameData() {
        currentGame = databaseHelper.getGameById(gameId);
        if (currentGame != null) {
            tvTitle.setText(currentGame.getTitle());
            tvGenre.setText(currentGame.getGenre());
            tvPrice.setText(String.format("$%.2f", currentGame.getPrice()));
            tvDescription.setText(currentGame.getDescription());

            // Load thumbnail image
            if (currentGame.getThumbnail() != null && !currentGame.getThumbnail().isEmpty()) {
                File imageFile = new File(currentGame.getThumbnail());
                if (imageFile.exists()) {
                    Glide.with(this)
                            .load(imageFile)
                            .placeholder(R.drawable.ic_launcher_background)
                            .into(ivThumbnail);
                } else {
                    ivThumbnail.setImageResource(R.drawable.ic_launcher_background);
                }
            } else {
                ivThumbnail.setImageResource(R.drawable.ic_launcher_background);
            }
        } else {
            Toast.makeText(this, "Failed to load game data", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupImageRecyclerView() {
        recyclerViewImages.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        imageAdapter = new GameImageAdapter(this);
        recyclerViewImages.setAdapter(imageAdapter);

        // Load additional images
        List<String> imagePaths = databaseHelper.getGameImages(gameId);
        if (imagePaths.isEmpty()) {
            recyclerViewImages.setVisibility(View.GONE);
            findViewById(R.id.tvAdditionalImages).setVisibility(View.GONE);
        } else {
            imageAdapter.setImagePaths(imagePaths);
            recyclerViewImages.setVisibility(View.VISIBLE);
            findViewById(R.id.tvAdditionalImages).setVisibility(View.VISIBLE);
        }
    }

    private void deleteGame() {
        if (databaseHelper.deleteGame(gameId)) {
            Toast.makeText(this, "Game deleted successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to delete game", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when returning from edit
        loadGameData();

        // Refresh images
        List<String> imagePaths = databaseHelper.getGameImages(gameId);
        if (imagePaths.isEmpty()) {
            recyclerViewImages.setVisibility(View.GONE);
            findViewById(R.id.tvAdditionalImages).setVisibility(View.GONE);
        } else {
            imageAdapter.setImagePaths(imagePaths);
            recyclerViewImages.setVisibility(View.VISIBLE);
            findViewById(R.id.tvAdditionalImages).setVisibility(View.VISIBLE);
        }
    }
}