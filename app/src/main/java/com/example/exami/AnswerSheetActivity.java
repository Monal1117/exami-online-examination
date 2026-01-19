package com.example.exami;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.exami.Model.QuestionStatus;
import com.example.exami.Database.DatabaseHelper;

import java.util.List;

public class AnswerSheetActivity extends AppCompatActivity {

    private GridLayout answerGrid;
    private List<QuestionStatus> questionStatusList;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_answer_sheet);

        answerGrid = findViewById(R.id.answerGrid);
        db = new DatabaseHelper(this);

        int historyId = getIntent().getIntExtra("historyId", -1);
        if (historyId == -1) {
            Toast.makeText(this, "Invalid history ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        questionStatusList = db.getQuestionStatuses(historyId);

        if (questionStatusList == null || questionStatusList.isEmpty()) {
            Toast.makeText(this, "No question status found for this history", Toast.LENGTH_SHORT).show();
            return;
        }

        for (QuestionStatus qs : questionStatusList) {
            TextView circle = new TextView(this);
            circle.setText(String.valueOf(qs.getQuestionNumber()));
            circle.setGravity(Gravity.CENTER);
            circle.setTextColor(Color.WHITE);
            circle.setPadding(10, 10, 10, 10);
            circle.setBackgroundResource(R.drawable.circle_background);

            switch (qs.getStatus()) {
                case "answered":
                    circle.setBackgroundTintList(ColorStateList.valueOf(Color.GREEN));
                    break;
                case "not_answered":
                    circle.setBackgroundTintList(ColorStateList.valueOf(Color.GRAY));
                    break;
                case "view_later":
                    circle.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFA500")));
                    break;
                default:
                    circle.setBackgroundTintList(ColorStateList.valueOf(Color.LTGRAY));
                    break;
            }

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 120;
            params.height = 120;
            params.setMargins(10, 10, 10, 10);
            circle.setLayoutParams(params);

            answerGrid.addView(circle);
        }
    }
}
