package com.example.igdbgamesearch;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class TwitchAuthClient {

    private static final String AUTH_URL = "https://id.twitch.tv/oauth2/token";
    private final OkHttpClient client = new OkHttpClient();
    private final Gson gson = new Gson();

    public interface AuthCallback {
        void onSuccess(String accessToken);
        void onFailure(String errorMessage);
    }

    /**
     * Fetches an OAuth token from Twitch.
     * @param clientId Your Twitch Client ID
     * @param clientSecret Your Twitch Client Secret
     * @param callback Result listener
     */
    public void getToken(String clientId, String clientSecret, AuthCallback callback) {
        RequestBody body = new FormBody.Builder()
                .add("client_id", clientId)
                .add("client_secret", clientSecret)
                .add("grant_type", "client_credentials")
                .build();

        Request request = new Request.Builder()
                .url(AUTH_URL)
                .post(body)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                callback.onFailure(e.getMessage());
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    String json = response.body().string();
                    TwitchTokenResponse tokenResponse = gson.fromJson(json, TwitchTokenResponse.class);
                    if (tokenResponse != null && tokenResponse.accessToken != null) {
                        callback.onSuccess(tokenResponse.accessToken);
                    } else {
                        callback.onFailure("Failed to parse token response");
                    }
                } else {
                    callback.onFailure("Response Error: " + response.code());
                }
            }
        });
    }

    // Helper class for GSON parsing
    private static class TwitchTokenResponse {
        @SerializedName("access_token")
        String accessToken;
        @SerializedName("expires_in")
        int expiresIn;
        @SerializedName("token_type")
        String tokenType;
    }
}
