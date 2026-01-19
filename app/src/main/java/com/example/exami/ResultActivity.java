package com.example.exami;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class ResultActivity extends AppCompatActivity {

    private TextView txtScore, txtCorrect, txtWrong;
    private Button btnTryAgain, btnShare, btnViewAnswers;

    private ArrayList<String> selectedAnswers = new ArrayList<>();
    private ArrayList<String> correctAnswers = new ArrayList<>();
    private ArrayList<String> questions = new ArrayList<>();
    private ArrayList<String> imagePaths = new ArrayList<>();
    private ArrayList<String> option1List = new ArrayList<>();
    private ArrayList<String> option2List = new ArrayList<>();
    private ArrayList<String> option3List = new ArrayList<>();
    private ArrayList<String> option4List = new ArrayList<>();
    private int total;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        // Link views
        txtScore = findViewById(R.id.txtScore);
        txtCorrect = findViewById(R.id.txtCorrect);
        txtWrong = findViewById(R.id.txtWrong);
        btnTryAgain = findViewById(R.id.btnTryAgain);
        btnShare = findViewById(R.id.btnShare);
        btnViewAnswers = findViewById(R.id.btnViewAnswers);

        // Retrieve data from Intent
        Intent intent = getIntent();
        selectedAnswers = intent.getStringArrayListExtra("selectedAnswers");
        correctAnswers = intent.getStringArrayListExtra("correctAnswers");
        questions = intent.getStringArrayListExtra("questions");
        imagePaths = intent.getStringArrayListExtra("imagePaths");
        option1List = intent.getStringArrayListExtra("option1List");
        option2List = intent.getStringArrayListExtra("option2List");
        option3List = intent.getStringArrayListExtra("option3List");
        option4List = intent.getStringArrayListExtra("option4List");
        total = intent.getIntExtra("total", 0);

        // Prevent nulls
        if (selectedAnswers == null) selectedAnswers = new ArrayList<>();
        if (correctAnswers == null) correctAnswers = new ArrayList<>();
        if (questions == null) questions = new ArrayList<>();
        if (imagePaths == null) imagePaths = new ArrayList<>();
        if (option1List == null) option1List = new ArrayList<>();
        if (option2List == null) option2List = new ArrayList<>();
        if (option3List == null) option3List = new ArrayList<>();
        if (option4List == null) option4List = new ArrayList<>();

        if (selectedAnswers.size() != correctAnswers.size()) {
            Toast.makeText(this, "Error loading results", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Calculate score
        int correct = 0;
        for (int i = 0; i < selectedAnswers.size(); i++) {
            String selected = selectedAnswers.get(i);
            String correctAns = correctAnswers.get(i);
            if (selected != null && correctAns != null &&
                    selected.trim().equalsIgnoreCase(correctAns.trim())) {
                correct++;
            }
        }

        int wrong = total - correct;

        // Show score
        txtScore.setText("🏆 Your Score: " + correct + " / " + total);
        txtCorrect.setText("✅ Correct: " + correct);
        txtWrong.setText("❌ Wrong: " + wrong);

        // Try again button
        btnTryAgain.setOnClickListener(v -> {
            Intent retryIntent = new Intent(ResultActivity.this, SelectCategoryActivity.class);
            retryIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(retryIntent);
            finish();
        });

        // Share button
        int finalCorrect = correct;
        btnShare.setOnClickListener(v -> {
            String message = "I scored " + finalCorrect + " out of " + total + " in the quiz! 🎉 Try it yourself!";
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, message);
            startActivity(Intent.createChooser(shareIntent, "Share your score via"));
        });

        // View answers button
        btnViewAnswers.setOnClickListener(v -> {
            Intent reviewIntent = new Intent(ResultActivity.this, ReviewAnswersActivity.class);
            reviewIntent.putStringArrayListExtra("questions", questions);
            reviewIntent.putStringArrayListExtra("correctAnswers", correctAnswers);
            reviewIntent.putStringArrayListExtra("selectedAnswers", selectedAnswers);
            reviewIntent.putStringArrayListExtra("imagePaths", imagePaths);
            reviewIntent.putStringArrayListExtra("option1List", option1List);
            reviewIntent.putStringArrayListExtra("option2List", option2List);
            reviewIntent.putStringArrayListExtra("option3List", option3List);
            reviewIntent.putStringArrayListExtra("option4List", option4List);
            startActivity(reviewIntent);
        });
    }
}
