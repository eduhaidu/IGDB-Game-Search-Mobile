package com.example.igdbgamesearch;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;

public class GameDetailsActivity extends AppCompatActivity {
    private TextView gameName;
    private TextView gameRating;
    private TextView gameSummary;
    private Button btnAddToFavorites;
    private ImageView gameCover;
    private Game game;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.game_details);

        gameName = findViewById(R.id.gameName);
        gameRating = findViewById(R.id.gameRating);
        gameSummary = findViewById(R.id.gameSummary);
        gameCover = findViewById(R.id.gameCover);
        btnAddToFavorites = findViewById(R.id.btnAddToFavorites);

        // Get the Game object from the intent
        game = getIntent().getParcelableExtra("PRODUCT_EXTRA");

        if(isGameInFavorites()){
            btnAddToFavorites.setText("Remove from Favorites");
        }
        else{
            btnAddToFavorites.setText("Add to Favorites");
        }

        if (game != null) {
            gameName.setText(game.getName());
            gameRating.setText(game.getRating());
            gameSummary.setText(game.getSummary());
            Glide.with(GameDetailsActivity.this)
                    .load(game.getImageUrl())
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(gameCover);
        } else {
            gameName.setText("No Game Found");
        }

        btnAddToFavorites.setOnClickListener(v -> addToFavorites());
    }

    private boolean isGameInFavorites(){
        SharedPreferences sharedPreferences = getSharedPreferences("Favorites", Context.MODE_PRIVATE);
        String favoritesJson = sharedPreferences.getString("favorite_list", "[]");

        Gson gson = new Gson();
        Type type = new TypeToken<ArrayList<Game>>() {}.getType();
        ArrayList<Game> favoriteList = gson.fromJson(favoritesJson, type);

        for(Game g : favoriteList){
            if(g.getName().equals(game.getName())){
                return true;
            }
        }
        return false;
    }

    private void addToFavorites() {
        if (game == null) return;

        SharedPreferences sharedPreferences = getSharedPreferences("Favorites", Context.MODE_PRIVATE);
        String favoritesJson = sharedPreferences.getString("favorite_list", "[]");
        
        Gson gson = new Gson();
        Type type = new TypeToken<ArrayList<Game>>() {}.getType();
        ArrayList<Game> favoriteList = gson.fromJson(favoritesJson, type);

        // Check if game is already in favorites
        boolean exists = false;
        for (Game g : favoriteList) {
            if (g.getName().equals(game.getName())) {
                exists = true;
                break;
            }
        }

        if (!exists) {
            favoriteList.add(game);
            String updatedJson = gson.toJson(favoriteList);
            sharedPreferences.edit().putString("favorite_list", updatedJson).apply();
            Toast.makeText(this, "Added to favorites!", Toast.LENGTH_SHORT).show();
        } else {
            favoriteList.remove(game);
            String updatedJson = gson.toJson(favoriteList);
            sharedPreferences.edit().putString("favorite_list", updatedJson).apply();
            Toast.makeText(this, "Removed from favorites!", Toast.LENGTH_SHORT).show();
        }
    }
}
