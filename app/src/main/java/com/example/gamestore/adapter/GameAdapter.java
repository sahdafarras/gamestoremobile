package com.example.gamestore.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide; // <-- WAJIB !!!
import com.example.gamestore.R;
import com.example.gamestore.model.Game;

import java.util.List;

public class GameAdapter extends RecyclerView.Adapter<GameAdapter.GameViewHolder> {

    private Context context;
    private List<Game> gameList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(int position);

        void onEditClick(int position);

        void onDeleteClick(int position);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public GameAdapter(Context context, List<Game> gameList) {
        this.context = context;
        this.gameList = gameList;
    }

    public void updateData(List<Game> newGameList) {
        this.gameList = newGameList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_game, parent, false);
        return new GameViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GameViewHolder holder, int position) {
        Game game = gameList.get(position);

        holder.tvTitle.setText(game.getTitle());
        holder.tvPrice.setText("$" + String.format("%.2f", game.getPrice()));
        holder.tvCategory.setText(game.getCategory());

        // ================================
        // FIX: Pastikan pakai getImagePath()
        // ================================
        String imagePath = game.getImagePath();

        if (imagePath != null && !imagePath.isEmpty()) {
            Glide.with(context)
                    .load(imagePath) // bisa URL / URI (content://)
                    .placeholder(R.drawable.ic_baseline_image_24)
                    .error(R.drawable.ic_baseline_image_24)
                    .into(holder.ivGameImage);
        } else {
            holder.ivGameImage.setImageResource(R.drawable.ic_baseline_image_24);
        }

        // Item click
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(position);
        });
    }

    @Override
    public int getItemCount() {
        return gameList.size();
    }

    public class GameViewHolder extends RecyclerView.ViewHolder {
        ImageView ivGameImage;
        TextView tvTitle;
        TextView tvPrice;
        TextView tvCategory;
        ImageView btnMore; // <-- DITAMBAH WAJIB!

        public GameViewHolder(@NonNull View itemView) {
            super(itemView);

            ivGameImage = itemView.findViewById(R.id.ivGameImage);
            tvTitle = itemView.findViewById(R.id.tvGameTitle);
            tvPrice = itemView.findViewById(R.id.tvGamePrice);
            tvCategory = itemView.findViewById(R.id.tvGameCategory);

            btnMore = itemView.findViewById(R.id.btnMore);

            btnMore.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos == RecyclerView.NO_POSITION) return; // <-- ANTI FORCE CLOSE
                showPopupMenu(btnMore, pos);
            });
        }

        private void showPopupMenu(View view, int position) {
            android.widget.PopupMenu popupMenu = new android.widget.PopupMenu(view.getContext(), view);
            popupMenu.getMenuInflater().inflate(R.menu.game_menu, popupMenu.getMenu());

            // FIX penting biar ga force close di HP tertentu
            try {
                java.lang.reflect.Field field = popupMenu.getClass().getDeclaredField("mPopup");
                field.setAccessible(true);
                Object menuPopupHelper = field.get(popupMenu);
                Class<?> classPopupHelper = Class.forName(menuPopupHelper.getClass().getName());
                java.lang.reflect.Method setForceIcons =
                        classPopupHelper.getMethod("setForceShowIcon", boolean.class);
                setForceIcons.invoke(menuPopupHelper, true);
            } catch (Exception ignored) {
            }

            popupMenu.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.menu_edit) {
                    if (listener != null) listener.onEditClick(position);
                    return true;
                } else if (item.getItemId() == R.id.menu_delete) {
                    if (listener != null) listener.onDeleteClick(position);
                    return true;
                }
                return false;
            });

            popupMenu.show();
        }
    }

    }