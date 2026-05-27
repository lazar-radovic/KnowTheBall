package com.example.knowtheball;

import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {
    private ImageButton btnSettings, btnClose, btnCloseDaily;
    private LinearLayout homePage, dailyPage, rankingPage, profilePage;
    private Button btnLogout, btnPlay, btnReset;
    private Spinner spinnerLang;
    private TextView tvQuizDate;
    private MaterialButton btnDaily, btnTournament;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // postavaljanje jezika
        SharedPreferences sp = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String savedLang = sp.getString("jezika", "en");
        updateLocale(savedLang);

        super.onCreate(savedInstanceState);
        com.jakewharton.threetenabp.AndroidThreeTen.init(this);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnSettings = findViewById(R.id.btnSettings);
        homePage = findViewById(R.id.homePage);
        dailyPage = findViewById(R.id.dailyPage);
        rankingPage = findViewById(R.id.rankingPage);
        profilePage = findViewById(R.id.profilePage);

        // postavljanje home fragmenta
        if (savedInstanceState == null) {
            replaceFragment(new fragment_home());
        }

        btnSettings.setOnClickListener(v -> settingsProzor());

        homePage.setOnClickListener(v -> {
            replaceFragment(new fragment_home());
            updateBottomMenuColors(R.id.homePage);
        });

        dailyPage.setOnClickListener(v -> {
            replaceFragment(new fragment_daily());
            updateBottomMenuColors(R.id.dailyPage);
        });

        rankingPage.setOnClickListener(v -> {
            replaceFragment(new fragment_ranking());
            updateBottomMenuColors(R.id.rankingPage);
        });

        profilePage.setOnClickListener(v -> {
            replaceFragment(new fragment_profile());
            updateBottomMenuColors(R.id.profilePage);
        });

        updateBottomMenuColors(R.id.homePage);

        proveriIntent();
    }

    // f-ja za zamenu fragmenta
    private void replaceFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_FADE)
                .commit();
    }

    private void settingsProzor() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_settings);

        btnClose = dialog.findViewById(R.id.btnClose);
        btnLogout = dialog.findViewById(R.id.btnLogout);
        btnReset = dialog.findViewById(R.id.btnReset);
        spinnerLang = dialog.findViewById(R.id.spinnerLang);

        if (btnClose != null) {
            btnClose.setOnClickListener(v -> dialog.dismiss());
        }

        if (btnReset != null) {
            btnReset.setOnClickListener(v -> {
                SharedPreferences sp = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                String currentUserId = sp.getString("userId", "guest");

                new Thread(() -> {
                    UserDatabase.getInstance(HomeActivity.this).zavrsenDanDao().resetStatistics(currentUserId);
                    
                    runOnUiThread(() -> {
                        android.widget.Toast.makeText(HomeActivity.this, "Statistics reset successful!", android.widget.Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        
                        // osvezava trenutni fragment
                        Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
                        if (currentFragment != null) {
                            if (currentFragment instanceof fragment_daily) {
                                replaceFragment(new fragment_daily());
                            } else if (currentFragment instanceof fragment_ranking) {
                                replaceFragment(new fragment_ranking());
                            } else if (currentFragment instanceof fragment_profile) {
                                replaceFragment(new fragment_profile());
                            }
                        }
                    });
                }).start();
            });
        }

        // spinner za jezike
        int[] flagImages = {R.drawable.uk, R.drawable.srbija};
        String[] languages = {"English", "Srpski"};

        LanguageAdapter adapter = new LanguageAdapter(this, languages, flagImages);
        if (spinnerLang != null) {
            spinnerLang.setAdapter(adapter);

            String trenutniJezik = getSharedPreferences("UserPrefs", MODE_PRIVATE).getString("jezika", "en");
            spinnerLang.setSelection(trenutniJezik.equals("sr") ? 1 : 0);

            spinnerLang.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    String selectedLang = (position == 0) ? "en" : "sr";
                    if (!selectedLang.equals(trenutniJezik)) {
                        setLocale(selectedLang);
                        dialog.dismiss();
                    }
                }
                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });
        }

        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                getSharedPreferences("UserPrefs", MODE_PRIVATE).edit().clear().apply();
                dialog.dismiss();
                Intent intent = new Intent(HomeActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        }
        dialog.show();
    }

    public void dailyProzor() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_daily);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        btnPlay = dialog.findViewById(R.id.btnPlay);
        btnCloseDaily = dialog.findViewById(R.id.btnCloseDaily);
        tvQuizDate= dialog.findViewById(R.id.tvQuizDate);

        // izvlacenje danasnjeg datuma
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String danasnjiDatum = sdf.format(new Date());

        // stavljanje datuam
        SimpleDateFormat prikazSdf = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        String datumZaPrikaz = prikazSdf.format(new Date());

        if (tvQuizDate != null) {
            tvQuizDate.setText("Play todays quiz\n" + datumZaPrikaz);
        }

        if (btnCloseDaily != null) {
            btnCloseDaily.setOnClickListener(v -> dialog.dismiss());
        }

        if (btnPlay != null) {
            btnPlay.setOnClickListener(v -> {
                dialog.dismiss();

                // pokretanje daily kviza
                Intent i = new Intent(HomeActivity.this, QuizActivity.class);
                i.putExtra("CATEGORY", "DAILY");
                i.putExtra("DATE", danasnjiDatum);
                startActivity(i);
            });
        }
        dialog.show();
    }

    public void tournamentProzor() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_tournament);

        // dizajn dialoga
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setLayout(android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        ImageButton btnCloseDialog = dialog.findViewById(R.id.btnCloseDialog);
        if (btnCloseDialog != null) {
            btnCloseDialog.setOnClickListener(v -> dialog.dismiss());
        }

        // postavljanje butona za turnire
        postaviKlikZaTurnir(dialog, R.id.btnPlayWorldCup, "WC");
        postaviKlikZaTurnir(dialog, R.id.btnPlayChampions, "UCL");
        postaviKlikZaTurnir(dialog, R.id.btnPlayPremier, "PL");
        postaviKlikZaTurnir(dialog, R.id.btnPlayEuros, "Euros");

        dialog.show();
    }

    // odabir kviza
    private void postaviKlikZaTurnir(Dialog dialog, int resId, String tournamentName) {
        View btn = dialog.findViewById(resId);
        if (btn != null) {
            btn.setOnClickListener(v -> {
                Intent i = new Intent(HomeActivity.this, QuizActivity.class);
                i.putExtra("CATEGORY", "TOURNAMENT");
                i.putExtra("TOURNAMENT_NAME", tournamentName);
                startActivity(i);
                dialog.dismiss();
            });
        }
    }

    public void clubProzor() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_club);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setLayout(android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        ImageButton btnCloseClubDialog = dialog.findViewById(R.id.btnCloseClubDialog);
        if (btnCloseClubDialog != null) {
            btnCloseClubDialog.setOnClickListener(v -> dialog.dismiss());
        }

        postaviKlikZaKlub(dialog, R.id.btnPlayArsenal, "Arsenal");
        postaviKlikZaKlub(dialog, R.id.btnPlayBarca, "Barca");
        postaviKlikZaKlub(dialog, R.id.btnPlayBayern, "Bayern");
        postaviKlikZaKlub(dialog, R.id.btnPlayChelsea, "Chelsea");
        postaviKlikZaKlub(dialog, R.id.btnPlayZvezda, "Zvezda");
        postaviKlikZaKlub(dialog, R.id.btnPlayInter, "Inter");
        postaviKlikZaKlub(dialog, R.id.btnPlayJuve, "Juventus");
        postaviKlikZaKlub(dialog, R.id.btnPlayLiverpool, "Liverpool");
        postaviKlikZaKlub(dialog, R.id.btnPlayCity, "City");
        postaviKlikZaKlub(dialog, R.id.btnPlayUnited, "United");
        postaviKlikZaKlub(dialog, R.id.btnPlayMilan, "Milan");
        postaviKlikZaKlub(dialog, R.id.btnPlayPartizan, "Partizan");
        postaviKlikZaKlub(dialog, R.id.btnPlayPsg, "PSG");
        postaviKlikZaKlub(dialog, R.id.btnPlayReal, "Real");
        postaviKlikZaKlub(dialog, R.id.btnPlaySpurs, "Spurs");

        dialog.show();
    }

    private void postaviKlikZaKlub(Dialog dialog, int resId, String clubName) {
        View btn = dialog.findViewById(resId);
        if (btn != null) {
            btn.setOnClickListener(v -> {
                Intent i = new Intent(HomeActivity.this, QuizActivity.class);
                i.putExtra("CATEGORY", "CLUB");
                i.putExtra("CLUB_NAME", clubName);
                startActivity(i);
                dialog.dismiss();
            });
        }
    }

    // pomoc sledecoj metodi
    private void setLocale(String langCode) {
        updateLocale(langCode);
        getSharedPreferences("UserPrefs", MODE_PRIVATE).edit().putString("jezika", langCode).apply();
        Intent intent = new Intent(this, HomeActivity.class);
        startActivity(intent);
        finish();
    }

    // promena jezika u aplikaciji
    private void updateLocale(String langCode) {
        Locale locale = new Locale(langCode);
        Locale.setDefault(locale);
        Resources resources = getResources();
        Configuration config = resources.getConfiguration();
        config.setLocale(locale);
        resources.updateConfiguration(config, resources.getDisplayMetrics());
    }

    // selektuje layoute u nav baru
    public void updateBottomMenuColors(int activeTabId) {
        homePage.setSelected(activeTabId == R.id.homePage);
        dailyPage.setSelected(activeTabId == R.id.dailyPage);
        rankingPage.setSelected(activeTabId == R.id.rankingPage);
        profilePage.setSelected(activeTabId == R.id.profilePage);
    }

    // zamena intenta
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        proveriIntent();
    }

    // prikazuje odabran ekran
    private void proveriIntent() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("OPEN_FRAGMENT")) {
            String fragmentName = intent.getStringExtra("OPEN_FRAGMENT");

            if ("home".equals(fragmentName)) {
                replaceFragment(new fragment_home());
                updateBottomMenuColors(R.id.homePage);
            }
            else if ("daily".equals(fragmentName)) {
                replaceFragment(new fragment_daily());
                updateBottomMenuColors(R.id.dailyPage);
            }

            intent.removeExtra("OPEN_FRAGMENT");
        }
    }
}