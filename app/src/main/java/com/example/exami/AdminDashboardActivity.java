package com.example.exami;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AdminDashboardActivity extends AppCompatActivity {
    Button btnAddCategory, btnAddQuestion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        btnAddCategory = findViewById(R.id.btnAddCategory);
        btnAddQuestion = findViewById(R.id.btnAddQuestion);

        btnAddCategory.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, AddCategoryActivity.class);
            startActivity(intent);
        });

        btnAddQuestion.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, AddQuestionActivity.class);
            startActivity(intent);
        });
    }
}
