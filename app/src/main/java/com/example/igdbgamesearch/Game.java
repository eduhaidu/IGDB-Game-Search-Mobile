package com.example.igdbgamesearch;

import android.os.Parcel;
import android.os.Parcelable;

public class Game implements Parcelable {
    private String name;
    private String summary;
    private String rating;
    private Cover cover;

    public Game(String name, String summary, String rating, Cover cover) {
        this.name = name;
        this.summary = summary;
        this.rating = rating;
        this.cover = cover;
    }

    protected Game(Parcel in) {
        name = in.readString();
        summary = in.readString();
        rating = in.readString();
        cover = in.readParcelable(Cover.class.getClassLoader());
    }

    public static final Creator<Game> CREATOR = new Creator<Game>() {
        @Override
        public Game createFromParcel(Parcel in) {
            return new Game(in);
        }

        @Override
        public Game[] newArray(int size) {
            return new Game[size];
        }
    };

    public String getName() { return name; }
    public String getSummary() { return summary; }
    public String getRating() { return rating; }
    public Cover getCover() { return cover; }

    public String getImageUrl() {
        if (cover != null && cover.url != null) {
            // IGDB URLs start with //, so we add https:
            // Also replace t_thumb with t_cover_big for better quality
            return "https:" + cover.url.replace("t_thumb", "t_cover_big");
        }
        return null;
    }

    @Override
    public int describeContents() { return 0; }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(name);
        dest.writeString(summary);
        dest.writeString(rating);
        dest.writeParcelable(cover, flags);
    }

    public static class Cover implements Parcelable {
        public String url;

        protected Cover(Parcel in) { url = in.readString(); }

        public static final Creator<Cover> CREATOR = new Creator<Cover>() {
            @Override
            public Cover createFromParcel(Parcel in) { return new Cover(in); }
            @Override
            public Cover[] newArray(int size) { return new Cover[size]; }
        };

        @Override
        public int describeContents() { return 0; }
        @Override
        public void writeToParcel(Parcel dest, int flags) { dest.writeString(url); }
    }
}
