package com.example.knowtheball;

import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Pair;
import android.view.View;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView logo = findViewById(R.id.logo_splash);

        new Handler().postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);

            // kreiranje animaciju za tranziciju
            ActivityOptions options = ActivityOptions.makeSceneTransitionAnimation(
                    SplashActivity.this,
                    logo,
                    "logoGlavni"
            );

            startActivity(intent, options.toBundle());

            // gasenje splasha nakon tranzicije
            new Handler().postDelayed(this::finish, 1000);
        }, 1400);
    }
}