package com.example.igdbgamesearch;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class FavoriteGamesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private GameAdapter adapter;
    private List<Game> favoriteGames = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.favorite_games);

        setupNavigation();

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadFavorites();

        adapter = new GameAdapter(favoriteGames);
        recyclerView.setAdapter(adapter);
    }

    private void setupNavigation() {
        findViewById(R.id.btnNavSearch).setOnClickListener(v -> {
            startActivity(new Intent(this, SearchActivity.class));
            finish(); // Optional: finish current activity to avoid stacking
        });
        findViewById(R.id.btnNavFavorites).setOnClickListener(v -> {
            // Already here
        });
        findViewById(R.id.btnNavHome).setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish(); // Optional: finish current activity to avoid stacking
        });
    }

    private void loadFavorites() {
        SharedPreferences sharedPreferences = getSharedPreferences("Favorites", Context.MODE_PRIVATE);
        String favoritesJson = sharedPreferences.getString("favorite_list", "[]");

        Gson gson = new Gson();
        Type type = new TypeToken<ArrayList<Game>>() {}.getType();
        List<Game> savedFavorites = gson.fromJson(favoritesJson, type);

        if (savedFavorites != null) {
            favoriteGames.clear();
            favoriteGames.addAll(savedFavorites);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFavorites();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }
}
