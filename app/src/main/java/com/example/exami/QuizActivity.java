package com.example.exami;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.exami.Database.DatabaseHelper;
import com.example.exami.Model.Question;

import java.util.ArrayList;
import java.util.List;

public class QuizActivity extends AppCompatActivity {

    private List<Question> questionList;
    private int currentIndex = 0;
    private int score = 0;
    private TextView questionTextView, timerTextView;
    private final Button[] optionButtons = new Button[4];
    private CountDownTimer countDownTimer;
    private DatabaseHelper dbHelper;

    private final ArrayList<String> selectedAnswers = new ArrayList<>();
    private final ArrayList<String> correctAnswers = new ArrayList<>();
    private final ArrayList<String> questionTexts = new ArrayList<>();

    private boolean isAnswered = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        questionTextView = findViewById(R.id.questionTextView);
        timerTextView = findViewById(R.id.timerTextView);
        optionButtons[0] = findViewById(R.id.option1);
        optionButtons[1] = findViewById(R.id.option2);
        optionButtons[2] = findViewById(R.id.option3);
        optionButtons[3] = findViewById(R.id.option4);

        dbHelper = new DatabaseHelper(this);

        String selectedCategory = getIntent().getStringExtra("category");
        int categoryId = dbHelper.getCategoryIdByName(selectedCategory);
        questionList = dbHelper.getQuestionsByCategory(categoryId);

        if (questionList == null || questionList.isEmpty()) {
            Toast.makeText(this, "No questions found!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Handle back press with modern API
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                new AlertDialog.Builder(QuizActivity.this)
                        .setTitle("Exit Quiz")
                        .setMessage("Are you sure you want to exit?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            if (countDownTimer != null) countDownTimer.cancel();
                            finish();
                        })
                        .setNegativeButton("No", null)
                        .show();
            }
        });

        loadQuestion();
    }

    private void loadQuestion() {
        if (currentIndex >= questionList.size()) {
            goToResult();
            return;
        }

        Log.d("QUIZ", "Loading Question " + currentIndex);
        resetButtonColors();
        enableOptions(true);
        isAnswered = false;

        Question q = questionList.get(currentIndex);
        questionTexts.add(q.getQuestionText());

        questionTextView.setText(String.format("Q%d: %s", currentIndex + 1, q.getQuestionText()));

        String[] options = {q.getOption1(), q.getOption2(), q.getOption3(), q.getOption4()};
        for (int i = 0; i < 4; i++) {
            optionButtons[i].setText(options[i]);
            int finalI = i;
            optionButtons[i].setOnClickListener(v -> handleAnswer(finalI));
        }

        startTimer();
    }

    private void startTimer() {
        countDownTimer = new CountDownTimer(15000, 1000) {
            public void onTick(long millisUntilFinished) {
                timerTextView.setText("Time: " + millisUntilFinished / 1000 + "s");
            }

            public void onFinish() {
                if (!isAnswered) {
                    Log.d("QUIZ", "Timer finished without answer");
                    isAnswered = true;
                    Question currentQuestion = questionList.get(currentIndex);

                    selectedAnswers.add("Not Answered");

                    int correctIndex = getCorrectIndex(currentQuestion.getCorrectAnswer());
                    if (correctIndex >= 0) {
                        correctAnswers.add(optionButtons[correctIndex].getText().toString());
                    } else {
                        correctAnswers.add("Unknown");
                    }

                    currentIndex++;
                    loadQuestion();
                }
            }
        }.start();
    }

    private void handleAnswer(int selected) {
        if (isAnswered) return;
        isAnswered = true;
        Log.d("QUIZ", "Answer selected for question " + currentIndex + ": Option " + selected);

        if (countDownTimer != null) countDownTimer.cancel();
        enableOptions(false);

        Question currentQuestion = questionList.get(currentIndex);
        int correctIndex = getCorrectIndex(currentQuestion.getCorrectAnswer());

        selectedAnswers.add(optionButtons[selected].getText().toString());

        if (correctIndex >= 0) {
            correctAnswers.add(optionButtons[correctIndex].getText().toString());
        } else {
            correctAnswers.add("Unknown");
        }

        if (selected == correctIndex) {
            score++;
            optionButtons[selected].setBackgroundColor(Color.GREEN);
        } else {
            optionButtons[selected].setBackgroundColor(Color.RED);
            if (correctIndex >= 0) {
                optionButtons[correctIndex].setBackgroundColor(Color.GREEN);
            }
        }

        currentIndex++;
        new Handler(Looper.getMainLooper()).postDelayed(this::loadQuestion, 1000);
    }

    private int getCorrectIndex(String correctAnswer) {
        switch (correctAnswer.toUpperCase()) {
            case "A": return 0;
            case "B": return 1;
            case "C": return 2;
            case "D": return 3;
            default: return -1;
        }
    }

    private void enableOptions(boolean enable) {
        for (Button btn : optionButtons) {
            btn.setEnabled(enable);
        }
    }

    private void resetButtonColors() {
        for (Button btn : optionButtons) {
            btn.setBackgroundColor(ContextCompat.getColor(this, android.R.color.darker_gray));
        }
    }

    private void goToResult() {
        if (!isAnswered && currentIndex < questionList.size()) {
            selectedAnswers.add("Not Answered");

            Question currentQuestion = questionList.get(currentIndex);
            int correctIndex = getCorrectIndex(currentQuestion.getCorrectAnswer());

            if (correctIndex >= 0) {
                correctAnswers.add(optionButtons[correctIndex].getText().toString());
            } else {
                correctAnswers.add("Unknown");
            }
        }

        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra("score", score);
        intent.putExtra("total", questionList.size());
        intent.putStringArrayListExtra("questions", questionTexts);
        intent.putStringArrayListExtra("selectedAnswers", selectedAnswers);
        intent.putStringArrayListExtra("correctAnswers", correctAnswers);
        startActivity(intent);
        finish();
    }
}
