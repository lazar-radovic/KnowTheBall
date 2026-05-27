package com.example.knowtheball;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;

public class fragment_home extends Fragment {
    private TextView tvWelcome;
    private MaterialButton btnDaily, btnTournament, btnClub;

    public fragment_home() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        tvWelcome = view.findViewById(R.id.tvWelcome);
        btnDaily = view.findViewById(R.id.btnDaily);
        btnTournament = view.findViewById(R.id.btnTournament);
        btnClub = view.findViewById(R.id.btnClub);

        // welcome poruka
        SharedPreferences sp = getActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String username = sp.getString("username", "Guest");
        tvWelcome.setText(getString(R.string.welcome_msg, username));

        // prebacivanje na daily dialog
        btnDaily.setOnClickListener(v -> {
            if (getActivity() instanceof HomeActivity) {
                HomeActivity activity = (HomeActivity) getActivity();

                activity.dailyProzor();
                activity.updateBottomMenuColors(R.id.dailyPage);
            }
        });

        // prebacivanje na tournament dialog
        btnTournament.setOnClickListener(v -> {
            if (getActivity() instanceof HomeActivity) {
                ((HomeActivity) getActivity()).tournamentProzor();
            }
        });

        // prebacivanje na club dialog
        btnClub.setOnClickListener(v -> {
            if (getActivity() instanceof HomeActivity) {
                ((HomeActivity) getActivity()).clubProzor();
            }
        });

        return view;
    }
}