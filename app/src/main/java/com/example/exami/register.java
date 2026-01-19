package com.example.exami;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.exami.Database.DatabaseHelper;
import com.example.exami.Model.user;

public class register extends AppCompatActivity {

    EditText nameEditText, emailEditText, passwordEditText;
    Button registerButton, loginButton;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        nameEditText = findViewById(R.id.editTextName);
        emailEditText = findViewById(R.id.editTextEmail);
        passwordEditText = findViewById(R.id.editTextPassword);
        registerButton = findViewById(R.id.buttonRegister);
        loginButton = findViewById(R.id.buttonLogin);
        dbHelper = new DatabaseHelper(this);

        registerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = nameEditText.getText().toString().trim();
                String email = emailEditText.getText().toString().trim();
                String password = passwordEditText.getText().toString().trim();

                if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(register.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                user newUser = new user(name, email, password);
                String result = dbHelper.registerUser(newUser);
                Toast.makeText(register.this, result, Toast.LENGTH_SHORT).show();

                if (result.equals("Registration successful")) {
                    Intent intent = new Intent(register.this, UserLogin.class); // Updated to LoginUser
                    startActivity(intent);
                    finish();
                }
            }
        });

        loginButton.setOnClickListener(v -> {
            startActivity(new Intent(register.this, UserLogin.class)); // Updated to LoginUser
            finish();
        });
    }
}
