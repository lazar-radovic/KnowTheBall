package com.example.knowtheball;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class fragment_ranking extends Fragment {

    private RecyclerView rvLeaderboard;
    private RankingAdapter adapter;
    private UserDatabase db;

    public fragment_ranking() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_ranking, container, false);

        rvLeaderboard = view.findViewById(R.id.rvLeaderboard);
        rvLeaderboard.setLayoutManager(new LinearLayoutManager(getContext()));

        db = UserDatabase.getInstance(getContext());

        ucitajRangListu();

        return view;
    }

    // izvlaci usere i sve njihove rezultate
    private void ucitajRangListu() {
        new Thread(() -> {
            try {
                List<UserRank> listaRankova = db.zavrsenDanDao().getLeaderboard();

                if (getActivity() != null) {
                    // povlacenje liste ako je user na ekranu
                    getActivity().runOnUiThread(() -> {
                        // provera da li je lista dobra
                        if (listaRankova != null && !listaRankova.isEmpty()) {
                            adapter = new RankingAdapter(listaRankova);
                            rvLeaderboard.setAdapter(adapter);
                        } else {
                            Toast.makeText(getContext(), "Nema podataka za rang listu.", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
                // ukoliko dojdje do greske
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}