package com.example.knowtheball;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class fragment_profile extends Fragment {

    private TextView tvUsername, tvClubName, tvEmail;
    private TextView tvTotalScore, tvDailyScore, tvTournamentScore, tvClubScore;
    private TextView tvQuizzesPlayed, tvDailyCount, tvTournamentCount, tvClubCount;
    private ImageView ivClub;
    private com.google.android.material.button.MaterialButton btnLogout;
    private UserDatabase db;

    public fragment_profile() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_fragment_profile, container, false);

        tvUsername = view.findViewById(R.id.tvProfileUsername);
        tvClubName = view.findViewById(R.id.tvProfileClubName);
        tvEmail = view.findViewById(R.id.tvProfileEmail);
        ivClub = view.findViewById(R.id.ivProfileClub);

        tvTotalScore = view.findViewById(R.id.tvTotalScore);
        tvDailyScore = view.findViewById(R.id.tvDailyScore);
        tvTournamentScore = view.findViewById(R.id.tvTournamentScore);
        tvClubScore = view.findViewById(R.id.tvClubScore);

        tvQuizzesPlayed = view.findViewById(R.id.tvQuizzesPlayed);
        tvDailyCount = view.findViewById(R.id.tvDailyCount);
        tvTournamentCount = view.findViewById(R.id.tvTournamentCount);
        tvClubCount = view.findViewById(R.id.tvClubCount);
        
        btnLogout = view.findViewById(R.id.btnLogoutProfile);

        // inicijalizacija baze
        db = UserDatabase.getInstance(getContext());

        ucitajPodatke();
        
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                if (getActivity() != null) {
                    getActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
                            .edit()
                            .clear()
                            .apply();

                    // vracanje na login page
                    android.content.Intent intent = new android.content.Intent(getActivity(), MainActivity.class);
                    intent.setFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    getActivity().finish();
                }
            });
        }

        return view;
    }

    private void ucitajPodatke() {
        if (getActivity() == null) return;

        SharedPreferences sp = getActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String username = sp.getString("username", "Guest");
        String userId = sp.getString("userId", "guest");
        int clubResId = sp.getInt("clubResId", R.drawable.ic_launcher_background);

        SharedPreferences baza = getActivity().getSharedPreferences("KorisnikBaza", Context.MODE_PRIVATE);
        String email = baza.getString(username + "_email", "No email");
        String clubName = baza.getString(username + "_club", "No club");

        // postavljanje osnovnih podataka
        tvUsername.setText(username);
        tvEmail.setText("email: " + email);
        tvClubName.setText(clubName);
        ivClub.setImageResource(clubResId);

        new Thread(() -> {
            int totalScore = db.zavrsenDanDao().getTotalScore(userId);
            int dailyScore = db.zavrsenDanDao().getScoreByCategory(userId, "DAILY");
            int tourneyScore = db.zavrsenDanDao().getScoreByCategory(userId, "TOURNAMENT");
            int clubScore = db.zavrsenDanDao().getScoreByCategory(userId, "CLUB");

            int totalCount = db.zavrsenDanDao().getTotalQuizzesPlayed(userId);
            int dailyCount = db.zavrsenDanDao().getCountByCategory(userId, "DAILY");
            int tourneyCount = db.zavrsenDanDao().getCountByCategory(userId, "TOURNAMENT");
            int clubCount = db.zavrsenDanDao().getCountByCategory(userId, "CLUB");

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    tvTotalScore.setText("Total score: " + totalScore + " pts");
                    tvDailyScore.setText("• Daily quizzes: " + dailyScore);
                    tvTournamentScore.setText("• Tournament Quizzes: " + tourneyScore);
                    tvClubScore.setText("• Club Quizzes: " + clubScore);

                    tvQuizzesPlayed.setText("Quizzes played: " + totalCount);
                    tvDailyCount.setText("• Daily quizzes: " + dailyCount);
                    tvTournamentCount.setText("• Tournament Quizzes: " + tourneyCount);
                    tvClubCount.setText("• Club Quizzes: " + clubCount);
                });
            }
        }).start();
    }
}