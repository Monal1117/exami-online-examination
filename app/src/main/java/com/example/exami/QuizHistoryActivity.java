package com.example.exami;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.exami.Adapter.QuizHistoryAdapter;
import com.example.exami.Database.DatabaseHelper;
import com.example.exami.Model.QuizHistory;

import java.util.ArrayList;
import java.util.List;

public class QuizHistoryActivity extends AppCompatActivity {

    RecyclerView historyRecyclerView;
    List<QuizHistory> historyList = new ArrayList<>();
    QuizHistoryAdapter adapter;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_history);

        historyRecyclerView = findViewById(R.id.historyRecyclerView);
        db = new DatabaseHelper(this);

        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String email = prefs.getString("email", "");

        historyList = db.getQuizHistory(email); // ✅ use the correct method and variable


        adapter = new QuizHistoryAdapter(this, historyList, history -> openAnswerSheet(history));

        historyRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        historyRecyclerView.setAdapter(adapter);
    }

    // Called when a quiz history item is clicked
    private void openAnswerSheet(QuizHistory history) {
        Intent intent = new Intent(this, AnswerSheetActivity.class);
        intent.putExtra("historyId", history.getId());
        startActivity(intent);
    }

}
