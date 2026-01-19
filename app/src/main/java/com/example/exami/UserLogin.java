package com.example.exami;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.exami.Database.DatabaseHelper;
import com.example.exami.Model.user;

public class UserLogin extends AppCompatActivity {

    EditText editTextEmail, editTextPassword;
    Button buttonLogin, buttonRegister;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_login);

        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonRegister = findViewById(R.id.buttonRegister);
        dbHelper = new DatabaseHelper(this);

        buttonLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String email = editTextEmail.getText().toString().trim();
                String password = editTextPassword.getText().toString().trim();

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(UserLogin.this, "Please enter both email and password", Toast.LENGTH_SHORT).show();
                    return;
                }

                user loggedInUser = dbHelper.loginUser(email, password);

                if (loggedInUser != null) {
                    // Save login session
                    SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString("name", loggedInUser.getName());
                    editor.putString("email", loggedInUser.getEmail());
                    editor.apply();

                    Toast.makeText(UserLogin.this, "Login Successful", Toast.LENGTH_SHORT).show();

                    // Navigate to profile
                    Intent intent = new Intent(UserLogin.this, SelectCategoryActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(UserLogin.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                }
            }
        });

        buttonRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(UserLogin.this, register.class));
            }
        });
    }
}
