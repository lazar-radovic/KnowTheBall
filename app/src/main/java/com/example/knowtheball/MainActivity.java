package com.example.knowtheball;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

public class MainActivity extends AppCompatActivity {
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private Button btnLogin;
    private Button btnLogin2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // provera da li je ulogovan
        SharedPreferences sp = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        if (sp.getBoolean("isLoggedIn", false)) {
            startActivity(new Intent(MainActivity.this, HomeActivity.class));
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnLogin2 = findViewById(R.id.btnLogin2);

        // prelazak na signup stranu
        if (btnLogin2 != null) {
            btnLogin2.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, SignUpActivity.class);
                startActivity(intent);
            });
        }

        btnLogin.setOnClickListener(v -> {
            String username = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (username.isEmpty()) {
                etEmail.setError("Username is required!");
                return;
            }
            if (password.isEmpty()) {
                etPassword.setError("Password is required!");
                return;
            }

            // baza gde se cuvaju podaci iz signup
            SharedPreferences baza = getSharedPreferences("KorisnikBaza", MODE_PRIVATE);
            // provera da li postoji lozinka za isti username
            String sacuvanaLozinka = baza.getString(username, null);

            if (sacuvanaLozinka != null && sacuvanaLozinka.equals(password)) {

                // nakon uspesnog logina ostaje ulogovan
                SharedPreferences.Editor editor = sp.edit();
                editor.putString("username", username);
                editor.putString("userId", username);
                editor.putBoolean("isLoggedIn", true);

                // izvlacenje grba kluba
                int clubResId = baza.getInt(username + "_clubResId", R.drawable.ic_launcher_background);
                editor.putInt("clubResId", clubResId);

                editor.apply();

                Toast.makeText(MainActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();

                startActivity(new Intent(MainActivity.this, HomeActivity.class));
                finish();
            } else {
                Toast.makeText(MainActivity.this, "Invalid username or password!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}