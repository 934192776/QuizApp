package com.example.quizapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TournamentAdapter extends RecyclerView.Adapter<TournamentAdapter.ViewHolder> {

    private List<Tournament> tournamentList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Tournament tournament);
    }

    public TournamentAdapter(List<Tournament> tournamentList, OnItemClickListener listener) {
        this.tournamentList = tournamentList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tournament, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Tournament t = tournamentList.get(position);

        holder.tvName.setText(t.getName());
        holder.tvInfo.setText("Category: " + t.getCategory()
                + "  |  Difficulty: " + t.getDifficulty());
        holder.tvDates.setText("📅 " + t.getStartDate() + " → " + t.getEndDate());
        holder.tvRating.setText("⭐ Rating: " + t.getRating() + "/5");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(t);
        });
    }

    @Override
    public int getItemCount() {
        return tournamentList.size();
    }

    public void updateList(List<Tournament> newList) {
        tournamentList.clear();
        tournamentList.addAll(newList);
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvInfo, tvDates, tvRating;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvTournamentName);
            tvInfo = itemView.findViewById(R.id.tvTournamentInfo);
            tvDates = itemView.findViewById(R.id.tvTournamentDates);
            tvRating = itemView.findViewById(R.id.tvTournamentRating);
        }
    }
}