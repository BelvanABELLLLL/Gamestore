package com.example.gamestore.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.gamestore.DatabaseHelper;
import com.example.gamestore.R;
import com.example.gamestore.adapter.GameAdapter;
import com.example.gamestore.model.Game;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private RecyclerView recyclerViewGames;
    private GameAdapter gameAdapter;
    private DatabaseHelper databaseHelper;
    private TextView tvWelcome, tvNoGames;
    private Button btnLogout, btnProfile, btnClearFilter;
    private EditText etSearch;
    private Spinner spinnerFilter;
    private FloatingActionButton fabAddGame;
    private String currentUsername;
    private String userRole;

    private List<Game> allGames = new ArrayList<>();
    private String currentSearchQuery = "";
    private String currentFilterGenre = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        initViews();
        databaseHelper = new DatabaseHelper(this);

        // Get current user dan role
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        currentUsername = prefs.getString("username", "User");
        userRole = prefs.getString("role", "user");

        // Tampilkan role di welcome message dan sembunyikan FAB untuk user biasa
        if ("user".equals(userRole)) {
            tvWelcome.setText("Welcome, " + currentUsername + "! (User)");
            fabAddGame.setVisibility(View.GONE);
        } else {
            tvWelcome.setText("Welcome, " + currentUsername + "! (Admin)");
            fabAddGame.setVisibility(View.VISIBLE);
        }

        setupFilterSpinner();
        setupRecyclerView();
        loadAllGames();
        setupSearchAndFilterListeners();

        fabAddGame.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, AddEditGameActivity.class));
        });

        btnLogout.setOnClickListener(v -> logout());
        btnProfile.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, ProfileActivity.class));
        });

        btnClearFilter.setOnClickListener(v -> clearFilters());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAllGames(); // Refresh list when returning from other activities
    }

    private void initViews() {
        recyclerViewGames = findViewById(R.id.recyclerViewGames);
        tvWelcome = findViewById(R.id.tvWelcome);
        tvNoGames = findViewById(R.id.tvNoGames);
        btnLogout = findViewById(R.id.btnLogout);
        btnProfile = findViewById(R.id.btnProfile);
        fabAddGame = findViewById(R.id.fabAddGame);
        etSearch = findViewById(R.id.etSearch);
        spinnerFilter = findViewById(R.id.spinnerFilter);
        btnClearFilter = findViewById(R.id.btnClearFilter);
    }

    private void setupFilterSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.genres,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilter.setAdapter(adapter);

        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentFilterGenre = parent.getItemAtPosition(position).toString();
                filterGames();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
    }

    private void setupSearchAndFilterListeners() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = s.toString().trim();
                filterGames();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            filterGames();
            return true;
        });
    }

    private void setupRecyclerView() {
        recyclerViewGames.setLayoutManager(new LinearLayoutManager(this));
        gameAdapter = new GameAdapter(this, userRole);
        recyclerViewGames.setAdapter(gameAdapter);

        gameAdapter.setOnGameClickListener(new GameAdapter.OnGameClickListener() {
            @Override
            public void onGameClick(Game game) {
                if (game != null) {
                    Intent intent = new Intent(DashboardActivity.this, GameDetailActivity.class);
                    intent.putExtra("GAME_ID", game.getId());
                    startActivity(intent);
                }
            }

            @Override
            public void onEditClick(Game game) {
                if (game != null) {
                    Intent intent = new Intent(DashboardActivity.this, AddEditGameActivity.class);
                    intent.putExtra("GAME_ID", game.getId());
                    startActivity(intent);
                }
            }

            @Override
            public void onDeleteClick(Game game) {
                if (game != null) {
                    if (databaseHelper.deleteGame(game.getId())) {
                        Toast.makeText(DashboardActivity.this, R.string.game_deleted_success, Toast.LENGTH_SHORT).show();
                        loadAllGames();
                    } else {
                        Toast.makeText(DashboardActivity.this, "Failed to delete game", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    private void loadAllGames() {
        allGames = databaseHelper.getAllGames();

        // NULL CHECK - JIKA DATABASE HELPER RETURN NULL
        if (allGames == null) {
            allGames = new ArrayList<>();
            Toast.makeText(this, "Error loading games", Toast.LENGTH_SHORT).show();
        }

        filterGames();
    }

    private void filterGames() {
        List<Game> filteredGames;

        if (currentSearchQuery.isEmpty() && currentFilterGenre.equals("All")) {
            // No filter applied
            filteredGames = allGames;
        } else {
            // Apply search and filter
            filteredGames = databaseHelper.searchGames(
                    currentSearchQuery.isEmpty() ? null : currentSearchQuery,
                    currentFilterGenre.equals("All") ? null : currentFilterGenre
            );

            // NULL CHECK UNTUK HASIL SEARCH
            if (filteredGames == null) {
                filteredGames = new ArrayList<>();
            }
        }

        if (filteredGames == null || filteredGames.isEmpty()) {
            tvNoGames.setVisibility(View.VISIBLE);
            recyclerViewGames.setVisibility(View.GONE);

            if (!currentSearchQuery.isEmpty() || !currentFilterGenre.equals("All")) {
                tvNoGames.setText(R.string.no_games_found);
            } else {
                tvNoGames.setText(R.string.no_games);
            }

            // SET LIST KOSONG KE ADAPTER
            if (gameAdapter != null) {
                gameAdapter.setGameList(new ArrayList<>());
            }
        } else {
            tvNoGames.setVisibility(View.GONE);
            recyclerViewGames.setVisibility(View.VISIBLE);
            if (gameAdapter != null) {
                gameAdapter.setGameList(filteredGames);
            }
        }
    }

    private void clearFilters() {
        etSearch.setText("");
        spinnerFilter.setSelection(0);
        currentSearchQuery = "";
        currentFilterGenre = "All";
        filterGames();
        Toast.makeText(this, R.string.filters_cleared, Toast.LENGTH_SHORT).show();
    }

    private void logout() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("is_logged_in", false);
        editor.remove("username");
        editor.remove("role");
        editor.apply();

        startActivity(new Intent(DashboardActivity.this, LoginActivity.class));
        finish();
    }
}