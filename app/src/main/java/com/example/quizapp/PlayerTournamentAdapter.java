package com.example.quizapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class PlayerTournamentAdapter extends RecyclerView.Adapter<PlayerTournamentAdapter.ViewHolder> {

    private List<Tournament> tournamentList;
    private List<String> statusList;  // 每个锦标赛的状态文字
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Tournament tournament, String status);
    }

    public PlayerTournamentAdapter(List<Tournament> tournamentList, List<String> statusList,
                                   OnItemClickListener listener) {
        this.tournamentList = tournamentList;
        this.statusList = statusList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tournament_player, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Tournament t = tournamentList.get(position);
        String status = statusList.get(position);

        holder.tvName.setText(t.getName());
        holder.tvInfo.setText("Category: " + t.getCategory()
                + "  |  Difficulty: " + t.getDifficulty());
        holder.tvDates.setText("📅 " + t.getStartDate() + " → " + t.getEndDate());
        holder.tvRating.setText("⭐ Rating: " + t.getRating() + "/5");
        holder.tvStatus.setText(status);

        // 根据状态设置不同颜色
        int color;
        switch (status) {
            case "ONGOING":
                color = android.graphics.Color.parseColor("#4CAF50"); // 绿色
                break;
            case "UPCOMING":
                color = android.graphics.Color.parseColor("#2196F3"); // 蓝色
                break;
            case "PAST":
                color = android.graphics.Color.parseColor("#9E9E9E"); // 灰色
                break;
            case "PARTICIPATED":
                color = android.graphics.Color.parseColor("#FF9800"); // 橙色
                break;
            default:
                color = android.graphics.Color.GRAY;
        }
        holder.tvStatus.setBackgroundColor(color);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(t, status);
        });
    }

    @Override
    public int getItemCount() {
        return tournamentList.size();
    }

    public void updateData(List<Tournament> newTournaments, List<String> newStatuses) {
        tournamentList.clear();
        tournamentList.addAll(newTournaments);
        statusList.clear();
        statusList.addAll(newStatuses);
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvInfo, tvDates, tvRating, tvStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvTournamentName);
            tvInfo = itemView.findViewById(R.id.tvInfo);
            tvDates = itemView.findViewById(R.id.tvDates);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}