package com.example.exami;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;


import androidx.appcompat.app.AppCompatActivity;


public class LoginActivity extends AppCompatActivity {
    Button btnAdminLogin, btnUserLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        btnAdminLogin = findViewById(R.id.btnAdminLogin);
        btnUserLogin = findViewById(R.id.btnUserLogin);

        btnAdminLogin.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, AdminLoginActivity.class);
            startActivity(intent);
        });

        btnUserLogin.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, UserLogin.class);
            startActivity(intent);
        });
    }
}
