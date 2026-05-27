package com.example.knowtheball;

import android.content.Intent;
import android.content.SharedPreferences; // Dodato
import android.os.Bundle;
import android.view.View;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class SignUpActivity extends AppCompatActivity {
    private TextInputEditText etEmail2;
    private TextInputEditText etUsername2;
    private TextInputEditText etPassword2;
    private TextInputEditText etConfirm;
    private AutoCompleteTextView autoCompleteClubs;
    private Button btnSignup;
    private Button btnSignup2;

    private ClubAdapter clubAdapter; // Polje za adapter

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_up);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etEmail2 = findViewById(R.id.etEmail2);
        etUsername2 = findViewById(R.id.etUsername2);
        etPassword2 = findViewById(R.id.etPassword2);
        etConfirm = findViewById(R.id.etConfirm);
        autoCompleteClubs = findViewById(R.id.autoCompleteClubs);
        btnSignup = findViewById(R.id.btnSignup);
        btnSignup2 = findViewById(R.id.btnSignup2);

        // prelazak na login stranu
        if (btnSignup2 != null) {
            btnSignup2.setOnClickListener(v -> finish()); // Samo zatvori ovaj Activity i vratiće te na Login
        }

        // priprema liste sa slikama
        List<ClubItem> clubList = new ArrayList<>();
        clubList.add(new ClubItem("Ajax", R.drawable.grb_ajax));
        clubList.add(new ClubItem("Arsenal", R.drawable.grb_arsenal));
        clubList.add(new ClubItem("Atletico Madrid", R.drawable.grb_atleti));
        clubList.add(new ClubItem("Barcelona", R.drawable.grb_barca));
        clubList.add(new ClubItem("Bayern Munich", R.drawable.grb_bayern));
        clubList.add(new ClubItem("Benfica", R.drawable.grb_benfica));
        clubList.add(new ClubItem("Borussia Dortmund", R.drawable.grb_bvb));
        clubList.add(new ClubItem("Chelsea", R.drawable.grb_chelsea));
        clubList.add(new ClubItem("Crvena Zvezda", R.drawable.grb_zvezda));
        clubList.add(new ClubItem("Fenerbahce", R.drawable.grb_fener));
        clubList.add(new ClubItem("Galatasaray", R.drawable.grb_gala));
        clubList.add(new ClubItem("Inter", R.drawable.grb_inter));
        clubList.add(new ClubItem("Juventus", R.drawable.grb_juve));
        clubList.add(new ClubItem("Liverpool", R.drawable.grb_liverpool));
        clubList.add(new ClubItem("Lyon", R.drawable.grb_lyon));
        clubList.add(new ClubItem("Manchester City", R.drawable.grb_city));
        clubList.add(new ClubItem("Manchester United", R.drawable.grb_united));
        clubList.add(new ClubItem("Marseille", R.drawable.grb_marseille));
        clubList.add(new ClubItem("Milan", R.drawable.grb_milan));
        clubList.add(new ClubItem("Napoli", R.drawable.grb_napoli));
        clubList.add(new ClubItem("Partizan", R.drawable.grb_partizan));
        clubList.add(new ClubItem("Porto", R.drawable.grb_porto));
        clubList.add(new ClubItem("Paris Saint-Germain", R.drawable.grb_psg));
        clubList.add(new ClubItem("PSV", R.drawable.grb_psv));
        clubList.add(new ClubItem("Real Madrid", R.drawable.grb_real));
        clubList.add(new ClubItem("Roma", R.drawable.grb_roma));
        clubList.add(new ClubItem("Sporting", R.drawable.grb_sporting));
        clubList.add(new ClubItem("Titel FK", R.drawable.grb_titel));
        clubList.add(new ClubItem("Tottenham Hotspur", R.drawable.grb_spurs));

        // namestanje klase ClubAdapter
        clubAdapter = new ClubAdapter(this, clubList);
        // povezivanje sa AutoCompleteTextView
        autoCompleteClubs.setAdapter(clubAdapter);
        autoCompleteClubs.setThreshold(1);
        // otvaranje liste na klik
        autoCompleteClubs.setOnClickListener(v -> autoCompleteClubs.showDropDown());

        btnSignup.setOnClickListener(v -> obradaPodataka());
    }

    private void obradaPodataka() {
        String email = etEmail2.getText().toString().trim();
        String username = etUsername2.getText().toString().trim();
        String password = etPassword2.getText().toString().trim();
        String confirmPass = etConfirm.getText().toString().trim();
        String selectedClub = autoCompleteClubs.getText().toString().trim();

        // provera polja
        if (email.isEmpty()) { etEmail2.setError("Email is required!"); return; }
        if (username.isEmpty()) { etUsername2.setError("Username is required!"); return; }
        if (password.isEmpty()) { etPassword2.setError("Password is required!"); return; }
        if (!password.equals(confirmPass)) {
            etConfirm.setError("Passwords don't match!");
            return;
        }

        // registracija preko SharedPreferences
        SharedPreferences baza = getSharedPreferences("KorisnikBaza", MODE_PRIVATE);

        // provera da li korisnik već postoji
        if (baza.contains(username)) {
            Toast.makeText(this, "User already exists!", Toast.LENGTH_SHORT).show();
        } else {
            SharedPreferences.Editor editor = baza.edit();

            // cuvanje lozinke preko username
            editor.putString(username, password);

            // cuvanje podataka za kasnije
            editor.putString(username + "_email", email);
            editor.putString(username + "_club", selectedClub);

            // stavljanje logoa za listu
            int clubResId = R.drawable.ic_launcher_background;
            for (int i = 0; i < clubAdapter.getCount(); i++) {
                ClubItem item = clubAdapter.getItem(i);
                if (item != null && item.getClubName().equals(selectedClub)) {
                    clubResId = item.getClubLogo();
                    break;
                }
            }
            editor.putInt(username + "_clubResId", clubResId);

            editor.apply();

            Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}