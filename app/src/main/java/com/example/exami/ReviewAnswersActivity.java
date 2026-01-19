package com.example.exami;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.util.ArrayList;

public class ReviewAnswersActivity extends AppCompatActivity {

    ArrayList<String> questions, correctAnswers, selectedAnswers, imagePaths;
    ArrayList<String> option1List, option2List, option3List, option4List;

    LinearLayout layoutContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_review_answers);

        layoutContainer = findViewById(R.id.layoutContainer);

        // Get data from intent
        questions = getIntent().getStringArrayListExtra("questions");
        correctAnswers = getIntent().getStringArrayListExtra("correctAnswers");
        selectedAnswers = getIntent().getStringArrayListExtra("selectedAnswers");
        imagePaths = getIntent().getStringArrayListExtra("imagePaths");
        option1List = getIntent().getStringArrayListExtra("option1List");
        option2List = getIntent().getStringArrayListExtra("option2List");
        option3List = getIntent().getStringArrayListExtra("option3List");
        option4List = getIntent().getStringArrayListExtra("option4List");

        if (questions == null || correctAnswers == null || selectedAnswers == null) {
            Toast.makeText(this, "Error loading answer sheet data", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Display each question
        for (int i = 0; i < questions.size(); i++) {
            LinearLayout itemLayout = new LinearLayout(this);
            itemLayout.setOrientation(LinearLayout.VERTICAL);
            itemLayout.setPadding(16, 16, 16, 16);
            itemLayout.setBackgroundColor(Color.parseColor("#F5F5F5"));
            itemLayout.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            itemLayout.setElevation(8);

            // Question
            TextView questionText = new TextView(this);
            questionText.setText("Q" + (i + 1) + ": " + questions.get(i));
            questionText.setTextColor(Color.BLACK);
            questionText.setTextSize(16);
            itemLayout.addView(questionText);

            // Image (if available)
            if (imagePaths != null && imagePaths.size() > i && imagePaths.get(i) != null && !imagePaths.get(i).isEmpty()) {
                ImageView imageView = new ImageView(this);
                File imgFile = new File(imagePaths.get(i));
                if (imgFile.exists()) {
                    imageView.setImageDrawable(Drawable.createFromPath(imgFile.getAbsolutePath()));
                    imageView.setAdjustViewBounds(true);
                    imageView.setMaxHeight(500);
                    imageView.setPadding(0, 10, 0, 10);
                    itemLayout.addView(imageView);
                }
            }

            // Always show selected answer
            TextView selectedText = new TextView(this);
            selectedText.setText("Your Answer: " + selectedAnswers.get(i));
            if (selectedAnswers.get(i).equals(correctAnswers.get(i))) {
                selectedText.setTextColor(Color.GREEN);
            } else {
                selectedText.setTextColor(Color.RED);
            }
            itemLayout.addView(selectedText);

            // Always show correct answer
            TextView correctText = new TextView(this);
            correctText.setText("Correct Answer: " + correctAnswers.get(i));
            correctText.setTextColor(Color.parseColor("#388E3C")); // Dark green
            itemLayout.addView(correctText);

            layoutContainer.addView(itemLayout);
        }

        // Go to Profile button
        Button goToProfile = findViewById(R.id.btnGoToProfile);
        goToProfile.setOnClickListener(v -> {
            Intent intent = new Intent(ReviewAnswersActivity.this, ProfileActivity.class);
            startActivity(intent);
            finish();
        });
    }
}
