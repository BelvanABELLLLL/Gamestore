package com.example.gamestore.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.gamestore.DatabaseHelper;
import com.example.gamestore.R;
import com.example.gamestore.model.Game;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class AddEditGameActivity extends AppCompatActivity {

    private EditText etTitle, etDescription, etPrice;
    private Spinner spinnerGenre;
    private Button btnSave, btnCancel, btnSelectThumbnail, btnSelectAdditionalImages;
    private ImageView ivThumbnailPreview;
    private DatabaseHelper databaseHelper;

    private boolean isEditMode = false;
    private int gameId = -1;
    private Game currentGame;

    private String thumbnailPath = "";
    private List<String> additionalImagePaths = new ArrayList<>();

    private static final int THUMBNAIL_REQUEST_CODE = 100;
    private static final int ADDITIONAL_IMAGES_REQUEST_CODE = 200;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_game);

        initViews();
        databaseHelper = new DatabaseHelper(this);

        // Check if editing existing game
        if (getIntent().hasExtra("GAME_ID")) {
            isEditMode = true;
            gameId = getIntent().getIntExtra("GAME_ID", -1);
            loadGameData();
        }

        setupGenreSpinner();

        btnSave.setOnClickListener(v -> saveGame());
        btnCancel.setOnClickListener(v -> finish());

        btnSelectThumbnail.setOnClickListener(v -> selectThumbnail());
        btnSelectAdditionalImages.setOnClickListener(v -> selectAdditionalImages());
    }

    private void initViews() {
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etPrice = findViewById(R.id.etPrice);
        spinnerGenre = findViewById(R.id.spinnerGenre);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        btnSelectThumbnail = findViewById(R.id.btnSelectThumbnail);
        btnSelectAdditionalImages = findViewById(R.id.btnSelectAdditionalImages);
        ivThumbnailPreview = findViewById(R.id.ivThumbnailPreview);
    }

    private void setupGenreSpinner() {
        // Load dari string array resource
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.genres,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGenre.setAdapter(adapter);
    }

    private void loadGameData() {
        currentGame = databaseHelper.getGameById(gameId);
        if (currentGame != null) {
            etTitle.setText(currentGame.getTitle());
            etDescription.setText(currentGame.getDescription());
            etPrice.setText(String.valueOf(currentGame.getPrice()));

            // Load thumbnail if exists
            if (currentGame.getThumbnail() != null && !currentGame.getThumbnail().isEmpty()) {
                thumbnailPath = currentGame.getThumbnail();
                try {
                    Uri imageUri = Uri.parse(thumbnailPath);
                    ivThumbnailPreview.setImageURI(imageUri);
                } catch (Exception e) {
                    // Jika gagal load image, set default
                    ivThumbnailPreview.setImageResource(R.drawable.ic_launcher_background);
                }
            }

            // Set genre spinner
            String[] genres = getResources().getStringArray(R.array.genres);
            for (int i = 0; i < genres.length; i++) {
                if (genres[i].equals(currentGame.getGenre())) {
                    spinnerGenre.setSelection(i);
                    break;
                }
            }
        }
    }

    private void selectThumbnail() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(intent, THUMBNAIL_REQUEST_CODE);
    }

    private void selectAdditionalImages() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(intent, ADDITIONAL_IMAGES_REQUEST_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();

            if (requestCode == THUMBNAIL_REQUEST_CODE) {
                // Handle thumbnail selection - simpan URI langsung
                thumbnailPath = uri.toString();
                ivThumbnailPreview.setImageURI(uri);
                Toast.makeText(this, R.string.thumbnail_selected, Toast.LENGTH_SHORT).show();
            }
            else if (requestCode == ADDITIONAL_IMAGES_REQUEST_CODE) {
                // Handle additional images selection - simpan URI langsung
                additionalImagePaths.add(uri.toString());
                String message = getString(R.string.additional_image_added, additionalImagePaths.size());
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void saveGame() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String genre = spinnerGenre.getSelectedItem().toString();

        if (title.isEmpty() || description.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, R.string.please_fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.enter_valid_price, Toast.LENGTH_SHORT).show();
            return;
        }

        if (isEditMode) {
            // Update existing game
            if (databaseHelper.updateGame(gameId, title, description, genre, price, thumbnailPath)) {
                // Save additional images
                saveAdditionalImages(gameId);
                Toast.makeText(this, R.string.game_updated_success, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, R.string.failed_update_game, Toast.LENGTH_SHORT).show();
            }
        } else {
            // Add new game dengan user ID yang benar
            SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
            String username = prefs.getString("username", "");
            int userId = databaseHelper.getUserIdByUsername(username);

            if (userId != -1) {
                long result = databaseHelper.addGame(title, description, genre, price, thumbnailPath, userId);
                if (result != -1) {
                    int newGameId = (int) result;
                    // Save additional images
                    saveAdditionalImages(newGameId);
                    Toast.makeText(this, R.string.game_added_success, Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, R.string.failed_add_game, Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, R.string.user_not_found, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void saveAdditionalImages(int gameId) {
        for (String imagePath : additionalImagePaths) {
            databaseHelper.addGameImage(gameId, imagePath);
        }
        additionalImagePaths.clear(); // Clear after saving
    }
}