package com.example.knowtheball;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

// ucitava podatke iz baze
public class RankingAdapter extends RecyclerView.Adapter<RankingAdapter.RankViewHolder> {

    private List<UserRank> rankList;

    public RankingAdapter(List<UserRank> rankList) {
        this.rankList = rankList;
    }

    // spremanje dizajna rankinga
    @NonNull
    @Override
    public RankViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // SADA KORISTIMO TVOJ CUSTOM XML: item_ranking
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.user_ranking, parent, false);
        return new RankViewHolder(view);
    }

    // ubacivanje podataka
    @Override
    public void onBindViewHolder(@NonNull RankViewHolder holder, int position) {
        UserRank current = rankList.get(position);

        holder.textName.setText((position + 1) + ". " + current.userId);
        holder.textScore.setText(String.valueOf(current.totalScore));

        if (current.clubResId != 0) {
            holder.ivClub.setImageResource(current.clubResId);
        }

        // samo za prvog
        if (position == 0) {
            holder.textName.setTextColor(0xFFFFD700);
        } else {
            holder.textName.setTextColor(0xFFFFFFFF);
        }
    }

    // prebrojava korisnike
    @Override
    public int getItemCount() {
        return rankList.size();
    }

    // cuvanje listi za ranking
    static class RankViewHolder extends RecyclerView.ViewHolder {
        TextView textName, textScore;
        ImageView ivClub;

        RankViewHolder(View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.tvRankName);
            textScore = itemView.findViewById(R.id.tvRankScore);
            ivClub = itemView.findViewById(R.id.ivRankClub);
        }
    }
}