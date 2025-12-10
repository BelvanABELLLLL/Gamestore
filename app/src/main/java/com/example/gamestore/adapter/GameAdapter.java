package com.example.gamestore.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.gamestore.R;
import com.example.gamestore.model.Game;
import java.util.List;

public class GameAdapter extends RecyclerView.Adapter<GameAdapter.GameViewHolder> {

    private Context context;
    private List<Game> gameList;
    private OnGameClickListener listener;
    private String userRole;

    public interface OnGameClickListener {
        void onGameClick(Game game);
        void onEditClick(Game game);
        void onDeleteClick(Game game);
    }

    public GameAdapter(Context context, String userRole) {
        this.context = context;
        this.userRole = userRole;
    }

    public void setGameList(List<Game> gameList) {
        this.gameList = gameList;
        notifyDataSetChanged();
    }

    public void setOnGameClickListener(OnGameClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public GameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_game, parent, false);
        return new GameViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GameViewHolder holder, int position) {
        // NULL CHECK UNTUK EXTRA SAFETY
        if (gameList == null || position < 0 || position >= gameList.size()) {
            return;
        }

        Game game = gameList.get(position);

        // NULL CHECK UNTUK GAME
        if (game == null) {
            holder.tvTitle.setText("Unknown Game");
            holder.tvGenre.setText("");
            holder.tvPrice.setText("");
            holder.ivThumbnail.setImageResource(R.drawable.ic_launcher_background);
            holder.btnEdit.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.GONE);
            return;
        }

        holder.tvTitle.setText(game.getTitle());
        holder.tvGenre.setText(game.getGenre());
        holder.tvPrice.setText(String.format("$%.2f", game.getPrice()));

        // Load thumbnail image
        if (game.getThumbnail() != null && !game.getThumbnail().isEmpty()) {
            try {
                Uri imageUri = Uri.parse(game.getThumbnail());
                Glide.with(context)
                        .load(imageUri)
                        .placeholder(R.drawable.ic_launcher_background)
                        .into(holder.ivThumbnail);
            } catch (Exception e) {
                holder.ivThumbnail.setImageResource(R.drawable.ic_launcher_background);
            }
        } else {
            holder.ivThumbnail.setImageResource(R.drawable.ic_launcher_background);
        }

        // SEMBUNYIKAN TOMBOL EDIT/DELETE UNTUK USER BIASA
        if ("user".equals(userRole)) {
            holder.btnEdit.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.GONE);
        } else {
            holder.btnEdit.setVisibility(View.VISIBLE);
            holder.btnDelete.setVisibility(View.VISIBLE);
        }

        // Click listeners - PERBAIKAN: GANTI cardView DENGAN itemView
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onGameClick(game);
            }
        });

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(game);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(game);
            }
        });
    }

    @Override
    public int getItemCount() {
        return gameList != null ? gameList.size() : 0;
    }

    public static class GameViewHolder extends RecyclerView.ViewHolder {
        // HAPUS: CardView cardView; (TIDAK DIPERLUKAN LAGI)
        ImageView ivThumbnail;
        TextView tvTitle, tvGenre, tvPrice;
        TextView btnEdit, btnDelete;

        public GameViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumbnail = itemView.findViewById(R.id.ivThumbnail);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvGenre = itemView.findViewById(R.id.tvGenre);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}