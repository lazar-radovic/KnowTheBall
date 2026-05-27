package com.example.knowtheball;

import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class QuizActivity extends AppCompatActivity {
    private MaterialButton btnNext, btnBackHome, btnPlayMore;
    private TextView tvQuestion, tvCounter, tvFinalScore;
    private LinearLayout layoutQuiz, layoutResult;
    private CountDownTimer countDownTimer;
    private ProgressBar quizTimer;
    private ObjectAnimator progressAnimator;

    private AppDatabase db;
    private UserDatabase userDb;
    private List<Question> questionList;
    private Button[] btnOptions = new Button[4];

    private int totalScore = 0;
    private int currentStreakBonus = 10;
    private int currentQuestionIndex = 0;
    private String currentDailyDate;
    private String category;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_quiz);

        // uzimanje kategorije i datuma
        category = getIntent().getStringExtra("CATEGORY");
        currentDailyDate = getIntent().getStringExtra("DATE");

        // uzimanje danasnjeg datuma
        if (currentDailyDate == null || currentDailyDate.isEmpty()) {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
            currentDailyDate = sdf.format(new java.util.Date());
        }

        inicijacija();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnNext.setOnClickListener(v -> {
            if (btnNext.getText().toString().equalsIgnoreCase("Finish")) {
                rezultat();
                if (countDownTimer != null) countDownTimer.cancel();
            } else {
                currentQuestionIndex++;
                pitanje();
            }
        });

        // vracanje na home page
        btnBackHome.setOnClickListener(v -> {
            Intent intent = new Intent(QuizActivity.this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            intent.putExtra("OPEN_FRAGMENT", "home");
            startActivity(intent);
            finish();
        });

        btnPlayMore.setOnClickListener(v -> {
            Intent intent = new Intent(QuizActivity.this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            intent.putExtra("OPEN_FRAGMENT", "daily");
            startActivity(intent);
            finish();
        });

        // inicijalizacija baze
        db = AppDatabase.getInstance(this);
        userDb = UserDatabase.getInstance(this);
        ucitavanjePitanja(category);
    }

    private void inicijacija() {
        quizTimer = findViewById(R.id.quizTimer);
        tvQuestion = findViewById(R.id.tvQuestion);
        tvCounter = findViewById(R.id.tvCounter);
        tvFinalScore = findViewById(R.id.tvFinalScore);
        btnNext = findViewById(R.id.btnNext);
        btnBackHome = findViewById(R.id.btnBackHome);
        btnPlayMore = findViewById(R.id.btnPlayMore);
        layoutQuiz = findViewById(R.id.layoutQuiz);
        layoutResult = findViewById(R.id.layoutResult);

        // povezivanje butona sa odgovorima
        btnOptions[0] = findViewById(R.id.btnOpt1);
        btnOptions[1] = findViewById(R.id.btnOpt2);
        btnOptions[2] = findViewById(R.id.btnOpt3);
        btnOptions[3] = findViewById(R.id.btnOpt4);

        // postavaljanje indexa za odgovore
        for (int i = 0; i < 4; i++) {
            final int index = i;
            btnOptions[i].setOnClickListener(v -> proveraOdgovora(index));
        }
    }

    private void ucitavanjePitanja(String category) {
        Log.d("QUIZ_DEBUG", "Kategorija iz intenta: " + category);

        String targetCategory;
        if ("CLUB".equals(category)) {
            targetCategory = getIntent().getStringExtra("CLUB_NAME");
        } else if ("TOURNAMENT".equals(category)) {
            targetCategory = getIntent().getStringExtra("TOURNAMENT_NAME");
        } else {
            targetCategory = "DAILY";
        }

        Log.d("QUIZ_DEBUG", "Tražim u bazi category: " + targetCategory + " i datum: " + currentDailyDate);

        new Thread(() -> {
            List<Question> lista;
            if ("DAILY".equals(targetCategory)) {
                lista = db.questionDao().getDailyQuestions(targetCategory, currentDailyDate);
            } else {
                lista = db.questionDao().getQuestionsForQuiz(targetCategory, 10);
            }

            runOnUiThread(() -> {
                if (lista != null && !lista.isEmpty()) {

                    if (this.questionList == null) {
                        this.questionList = new ArrayList<>();
                    }

                    this.questionList.clear();
                    this.questionList.addAll(lista);

                    pitanje();
                } else {
                    Log.e("QUIZ_DEBUG", "Baza je vratila praznu listu za: " + category + " i datum: " + currentDailyDate);
                    Toast.makeText(this, "Nema dostupnih pitanja za danas!", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        }).start();
    }

    private void pitanje() {
        if (countDownTimer != null) countDownTimer.cancel();
        btnNext.setVisibility(View.GONE);

        tvCounter.setText((currentQuestionIndex + 1) + "/" + questionList.size());

        // uzima pitanje iz liste
        Question q = questionList.get(currentQuestionIndex);

        // provera jezika
        String lang = getSharedPreferences("UserPrefs", MODE_PRIVATE).getString("jezika", "en");
        Log.d("QUIZ_DEBUG", "Trenutni jezik u kvizu: " + lang);

        // promena samo texta pitanja
        if ("sr".equals(lang)) {
            tvQuestion.setText(q.questionTextSr);
        } else {
            tvQuestion.setText(q.questionTextEn);
        }

        // postavaljanje texta za buttons
        btnOptions[0].setText(q.option1);
        btnOptions[1].setText(q.option2);
        btnOptions[2].setText(q.option3);
        btnOptions[3].setText(q.option4);

        for (int i = 0; i < 4; i++) {
            MaterialButton btn = (MaterialButton) btnOptions[i];

            btn.setEnabled(true);
            btn.setBackgroundTintList(ColorStateList.valueOf(Color.WHITE));
            btn.setStrokeWidth(0);
        }

        // provera da li je poslednje pitanje
        if (currentQuestionIndex == questionList.size() - 1) {
            btnNext.setText("Finish");
        } else {
            btnNext.setText("Next");
        }

        timer();
    }

    private void timer() {
        quizTimer.setMax(1000);
        quizTimer.setProgress(1000);

        // animacija progresa
        progressAnimator = ObjectAnimator.ofInt(quizTimer, "progress", 1000, 0);
        progressAnimator.setDuration(10000); // 10 sekundi
        progressAnimator.setInterpolator(new android.view.animation.LinearInterpolator()); // Bitno: da klizi ravnomerno
        progressAnimator.start();

        // postavljanje timera
        countDownTimer = new CountDownTimer(10000, 1000) {
            public void onTick(long millisUntilFinished) {
            }

            public void onFinish() {
                proveraOdgovora(-1);
            }
        }.start();
    }

    private void proveraOdgovora(int selectedIndex) {
        com.google.android.material.button.MaterialButton correctBtn = (com.google.android.material.button.MaterialButton) btnOptions[selectedIndex];
        // da progres bar bude smooth
        if (countDownTimer != null) countDownTimer.cancel();
        if (progressAnimator != null) progressAnimator.cancel();

        int correctIndex = questionList.get(currentQuestionIndex).correctAnswerIndex;

        for (Button b : btnOptions) b.setEnabled(false);

        int trajanjeAnimacije = 400;

        // ako je odgovor tacan
        if (selectedIndex == correctIndex) {
            animacija(
                    (MaterialButton) btnOptions[selectedIndex],
                    Color.WHITE, // Početna boja
                    Color.parseColor("#88E788"),
                    Color.parseColor("#053305"),
                    trajanjeAnimacije
            );
            totalScore += currentStreakBonus;
            currentStreakBonus += 2;

            // ako je netacan odgovor
        } else {
            if (selectedIndex != -1) {
                animacija(
                        (MaterialButton) btnOptions[selectedIndex],
                        Color.WHITE,
                        Color.parseColor("#FF746C"),
                        Color.parseColor("#7A3734"),
                        trajanjeAnimacije
                );
            }

            // ako je netacno pokazuje koji je tacan
            animacija(
                    (MaterialButton) btnOptions[correctIndex],
                    Color.WHITE,
                    Color.parseColor("#88E788"),
                    Color.parseColor("#053305"),
                    trajanjeAnimacije
            );
            totalScore -= 5;
            if (totalScore < 0) totalScore = 0;
            currentStreakBonus = 10;
        }
        btnNext.postDelayed(() -> btnNext.setVisibility(View.VISIBLE), trajanjeAnimacije);
    }

    private void animacija(MaterialButton dugme, int prvaBoja, int drugaBoja, int border, int duration) {
        // animiranje boje dugmeta
        ValueAnimator colorAnimation = ValueAnimator.ofObject(new ArgbEvaluator(), prvaBoja, drugaBoja);
        colorAnimation.setDuration(duration);
        colorAnimation.addUpdateListener(animator -> {
            dugme.setBackgroundTintList(ColorStateList.valueOf((int) animator.getAnimatedValue()));
        });

        // animiranje bordera
        ValueAnimator strokeAnimation = ValueAnimator.ofInt(0, 4);
        strokeAnimation.setDuration(duration);
        dugme.setStrokeColor(ColorStateList.valueOf(border));
        strokeAnimation.addUpdateListener(animator -> {
            dugme.setStrokeWidth((int) animator.getAnimatedValue());
        });

        colorAnimation.start();
        strokeAnimation.start();
    }
    private void rezultat() {
        layoutQuiz.setVisibility(View.GONE);
        layoutResult.setVisibility(View.VISIBLE);

        // postavljanje animatora da ide do konacnog rezultata
        ValueAnimator scoreAnimator = ValueAnimator.ofInt(0, totalScore);

        // trajanje animacije
        scoreAnimator.setDuration(1500);
        scoreAnimator.setInterpolator(new android.view.animation.DecelerateInterpolator());

        // menjanje teksta za svaki poen
        scoreAnimator.addUpdateListener(animation -> {
            int animatedValue = (int) animation.getAnimatedValue();
            tvFinalScore.setText(animatedValue + " pts");
        });

        SharedPreferences sp = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String loggedInUserId = sp.getString("userId", "guest");

        int clubResId = sp.getInt("clubResId", R.drawable.ic_launcher_background);

        if (currentDailyDate != null) {
            new Thread(() -> {
                // cuvanje rezultata
                userDb.zavrsenDanDao().markAsCompleted(new ZavrsenDan(currentDailyDate, loggedInUserId, category, totalScore, clubResId));

                android.util.Log.d("DB_SAVE", "Sačuvano: User=" + loggedInUserId + ", Cat=" + category + ", Score=" + totalScore);
            }).start();
        }

        scoreAnimator.start();
    }
}