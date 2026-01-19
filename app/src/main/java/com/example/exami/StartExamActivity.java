package com.example.exami;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.exami.Database.DatabaseHelper;
import com.example.exami.Model.Question;
import com.google.android.material.navigation.NavigationView;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class StartExamActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private TextView questionText, timerText, categoryNameText;
    private RadioGroup optionsGroup;
    private RadioButton opt1, opt2, opt3, opt4;
    private Button nextButton, previousButton, btnEndExam;
    private ImageView questionImage;

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;

    private List<Question> questionList;
    private int currentIndex = 0;
    private String[] selectedAnswers;

    private CountDownTimer countDownTimer;
    private static final long TIME_PER_QUESTION = 60000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_start_exam);

        // Setup toolbar and drawer
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Initialize views
        questionText = findViewById(R.id.questionText);
        timerText = findViewById(R.id.timerText);
        categoryNameText = findViewById(R.id.categoryNameText);
        optionsGroup = findViewById(R.id.optionsGroup);
        opt1 = findViewById(R.id.option1);
        opt2 = findViewById(R.id.option2);
        opt3 = findViewById(R.id.option3);
        opt4 = findViewById(R.id.option4);
        nextButton = findViewById(R.id.nextButton);
        previousButton = findViewById(R.id.previousButton);
        btnEndExam = findViewById(R.id.endExamButton);
        questionImage = findViewById(R.id.questionImageView);

        int categoryId = getIntent().getIntExtra("categoryId", -1);
        String categoryName = getIntent().getStringExtra("categoryName");
        categoryNameText.setText(categoryName != null ? categoryName : "");

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        questionList = dbHelper.getQuestionsByCategory(categoryId);
        selectedAnswers = new String[questionList.size()];

        if (questionList.isEmpty()) {
            Toast.makeText(this, "No questions available", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        startTimer();
        loadQuestion();

        nextButton.setOnClickListener(v -> {
            saveAnswer();
            if (currentIndex < questionList.size() - 1) {
                currentIndex++;
                loadQuestion();
            }
        });

        previousButton.setOnClickListener(v -> {
            saveAnswer();
            if (currentIndex > 0) {
                currentIndex--;
                loadQuestion();
            }
        });

        btnEndExam.setOnClickListener(v -> showEndExamDialog());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    new AlertDialog.Builder(StartExamActivity.this)
                            .setTitle("Exit Exam?")
                            .setMessage("Are you sure you want to exit the exam? Your progress will be lost.")
                            .setPositiveButton("Yes", (dialog, which) -> {
                                if (countDownTimer != null) countDownTimer.cancel();
                                finish();
                            })
                            .setNegativeButton("No", null)
                            .show();
                }
            }
        });
    }

    private void startTimer() {
        long totalExamTime = questionList.size() * TIME_PER_QUESTION;

        countDownTimer = new CountDownTimer(totalExamTime, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long seconds = (millisUntilFinished / 1000) % 60;
                long minutes = (millisUntilFinished / (1000 * 60)) % 60;
                long hours = (millisUntilFinished / (1000 * 60 * 60));
                timerText.setText(String.format("Time: %02d:%02d:%02d", hours, minutes, seconds));
            }

            @Override
            public void onFinish() {
                Toast.makeText(StartExamActivity.this, "Time's up!", Toast.LENGTH_SHORT).show();
                saveAnswer();
                goToResult();
            }
        }.start();
    }

    private void loadQuestion() {
        Question q = questionList.get(currentIndex);
        questionText.setText(q.getQuestionText());
        opt1.setText(q.getOption1());
        opt2.setText(q.getOption2());
        opt3.setText(q.getOption3());
        opt4.setText(q.getOption4());
        optionsGroup.clearCheck();

        String selected = selectedAnswers[currentIndex];
        if (selected != null) {
            if (selected.equals(opt1.getText().toString())) opt1.setChecked(true);
            else if (selected.equals(opt2.getText().toString())) opt2.setChecked(true);
            else if (selected.equals(opt3.getText().toString())) opt3.setChecked(true);
            else if (selected.equals(opt4.getText().toString())) opt4.setChecked(true);
        }

        if (q.getImagePath() != null && !q.getImagePath().isEmpty()) {
            File imgFile = new File(q.getImagePath());
            if (imgFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                questionImage.setImageBitmap(bitmap);
                questionImage.setVisibility(View.VISIBLE);
            } else {
                questionImage.setVisibility(View.GONE);
            }
        } else {
            questionImage.setVisibility(View.GONE);
        }

        // Show/hide buttons
        previousButton.setVisibility(currentIndex == 0 ? View.GONE : View.VISIBLE);
        nextButton.setVisibility(currentIndex == questionList.size() - 1 ? View.GONE : View.VISIBLE);
        btnEndExam.setVisibility(currentIndex == questionList.size() - 1 ? View.VISIBLE : View.GONE);
    }

    private void saveAnswer() {
        int selectedId = optionsGroup.getCheckedRadioButtonId();
        if (selectedId != -1) {
            RadioButton selected = findViewById(selectedId);
            selectedAnswers[currentIndex] = selected.getText().toString();
        }
    }

    private void showEndExamDialog() {
        new AlertDialog.Builder(this)
                .setTitle("End Exam")
                .setMessage("Do you really want to end the exam?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    saveAnswer();
                    goToResult();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void goToResult() {
        if (countDownTimer != null) countDownTimer.cancel();

        ArrayList<String> selectedList = new ArrayList<>();
        ArrayList<String> correctList = new ArrayList<>();
        ArrayList<String> questionTextList = new ArrayList<>();
        ArrayList<String> imagePaths = new ArrayList<>();

        int correct = 0, wrong = 0;

        for (int i = 0; i < questionList.size(); i++) {
            Question q = questionList.get(i);
            String selected = selectedAnswers[i];
            String correctText = "";

            switch (q.getCorrectAnswer()) {
                case "A": correctText = q.getOption1(); break;
                case "B": correctText = q.getOption2(); break;
                case "C": correctText = q.getOption3(); break;
                case "D": correctText = q.getOption4(); break;
            }

            questionTextList.add(q.getQuestionText());
            selectedList.add(selected != null ? selected : "Not Answered");
            correctList.add(correctText);
            imagePaths.add(q.getImagePath() != null ? q.getImagePath() : "");

            if (selected != null && selected.equals(correctText)) correct++;
            else if (selected != null) wrong++;
        }

        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra("correct", correct);
        intent.putExtra("wrong", wrong);
        intent.putExtra("total", questionList.size());
        intent.putStringArrayListExtra("questions", questionTextList);
        intent.putStringArrayListExtra("selectedAnswers", selectedList);
        intent.putStringArrayListExtra("correctAnswers", correctList);
        intent.putStringArrayListExtra("imagePaths", imagePaths);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
        } else if (id == R.id.nav_home) {
            startActivity(new Intent(this, MainActivity.class));
        } else if (id == R.id.nav_logout) {
            Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }
}
