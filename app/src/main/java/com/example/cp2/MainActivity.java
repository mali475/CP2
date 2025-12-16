package com.example.cp2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    TextView tvWelcome;
    Button btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvWelcome = findViewById(R.id.tvWelcome);
        btnLogout = findViewById(R.id.btnLogout);

        // 🔐 CHECK LOGIN
        String username = getIntent().getStringExtra("USERNAME");

        if (username == null) {
            Intent intent = new Intent(MainActivity.this, signinActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        tvWelcome.setText("Welcome, " + username + "!\nYou have successfully logged in");

        // LOGOUT
        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, signinActivity.class);
            startActivity(intent);
            finish();
        });
    }
}
