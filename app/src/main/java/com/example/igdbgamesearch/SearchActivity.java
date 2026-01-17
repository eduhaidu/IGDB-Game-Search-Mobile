package com.example.igdbgamesearch;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class SearchActivity extends AppCompatActivity {
    private final String CLIENT_ID = "s1po067je5v6r03pb7c1licqg6j92y";
    private final String CLIENT_SECRET = "h6af46bpkf9vy3mw02n0isl2we2tbi";

    private TwitchAuthClient authClient = new TwitchAuthClient();
    private String oauthToken = "";
    
    private RecyclerView recyclerView;
    private GameAdapter adapter;
    private List<Game> gameList = new ArrayList<>();
    private Gson gson = new Gson();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);
        
        setupNavigation();

        recyclerView = findViewById(R.id.searchRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GameAdapter(gameList);
        recyclerView.setAdapter(adapter);

        authClient.getToken(CLIENT_ID, CLIENT_SECRET, new TwitchAuthClient.AuthCallback(){
            @Override
            public void onSuccess(String accessToken) {
                oauthToken = accessToken;
            }

            @Override
            public void onFailure(String errorMessage) {
                Log.e("IGDB", "Auth Error: " + errorMessage);
            }
        });

        EditText searchInput = findViewById(R.id.searchEditText);
        searchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                String gameName = searchInput.getText().toString();
                if (!gameName.isEmpty() && !oauthToken.isEmpty()) {
                    searchGame(gameName);
                }
                return true;
            }
            return false;
        });

        Button searchButton = findViewById(R.id.searchButton);
        searchButton.setOnClickListener(v -> {
            String gameName = searchInput.getText().toString();
            if (!gameName.isEmpty() && !oauthToken.isEmpty()) {
                searchGame(gameName);
            }
        });
    }

    private void setupNavigation() {
        findViewById(R.id.btnNavHome).setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
        findViewById(R.id.btnNavSearch).setOnClickListener(v -> {
            // Already here
        });
        findViewById(R.id.btnNavFavorites).setOnClickListener(v -> {
            startActivity(new Intent(this, FavoriteGamesActivity.class));
            finish();
        });
    }

    private void searchGame(String gameName){
        OkHttpClient client = new OkHttpClient();
        // Include cover.url in fields
        String bodyContent = "fields name, summary, rating, cover.url; search \"" + gameName + "\"; limit 20;";
        RequestBody body = RequestBody.create(bodyContent, MediaType.parse("text/plain"));

        Request request = new Request.Builder()
                .url("https://api.igdb.com/v4/games")
                .post(body)
                .addHeader("Client-ID", CLIENT_ID)
                .addHeader("Authorization", "Bearer " + oauthToken)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null){
                    String jsonResult = response.body().string();
                    Type listType = new TypeToken<List<Game>>(){}.getType();
                    List<Game> results = gson.fromJson(jsonResult, listType);

                    runOnUiThread(() -> {
                        gameList.clear();
                        if (results != null) {
                            gameList.addAll(results);
                        }
                        adapter.notifyDataSetChanged();
                    });
                }
            }
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e("IGDB", "Network Error: " + e.getMessage());
            }
        });
    }
}
