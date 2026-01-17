package com.example.igdbgamesearch;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class GameAdapter extends RecyclerView.Adapter<GameAdapter.VH>{
    private List<Game> games;

    public GameAdapter(List<Game> products) {
        this.games = products;
    }

    public void submit(List<Game> newGames){
        //games.clear();
        games.addAll(newGames);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.game_item, parent, false);
        return new VH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Game game = games.get(position);
        holder.bind(game);
    }

    @Override
    public int getItemCount() {
        return games.size();
    }

    class VH extends RecyclerView.ViewHolder{
        TextView name;
        TextView rating;
        TextView summaryPreview;
        ImageView coverImage;

        public VH(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.name);
            rating = itemView.findViewById(R.id.rating);
            summaryPreview = itemView.findViewById(R.id.summary_preview);
            coverImage = itemView.findViewById(R.id.game_cover);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = getAdapterPosition();
                    if(position != RecyclerView.NO_POSITION){
                        Game game = games.get(position);
                        Context context = itemView.getContext();
                        Intent intent = new Intent(context, GameDetailsActivity.class);
                        intent.putExtra("PRODUCT_EXTRA", game);
                        context.startActivity(intent);
                    }
                }
            });
        }
        
        public void bind(Game game){
            name.setText(game.getName());
            rating.setText("Rating: " + (game.getRating() != null ? game.getRating() : "N/A"));
            if (summaryPreview != null) {
                summaryPreview.setText(game.getSummary());
            }
            
            Glide.with(itemView.getContext())
                .load(game.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(coverImage);
        }
    }
}
