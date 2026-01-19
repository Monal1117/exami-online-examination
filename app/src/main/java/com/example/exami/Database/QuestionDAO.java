package com.example.exami.Database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.exami.Model.Question;

import java.util.ArrayList;

public class QuestionDAO {

    private DatabaseHelper dbHelper;

    public QuestionDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // Insert a question
    public boolean insertQuestion(Question q) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("category_id", q.getCategoryId());
        values.put("question_text", q.getQuestionText());
        values.put("option1", q.getOption1());
        values.put("option2", q.getOption2());
        values.put("option3", q.getOption3());
        values.put("option4", q.getOption4());
        values.put("correct_answer", q.getCorrectAnswer()); // Updated to string field

        long result = db.insert("Questions", null, values);
        db.close();
        return result != -1;
    }

    // Get all questions for a specific category name
    public ArrayList<Question> getQuestionsByCategory(String categoryName) {
        ArrayList<Question> questionList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        int categoryId = getCategoryIdByName(categoryName);
        if (categoryId == -1) return questionList;

        Cursor cursor = db.query("Questions", null,
                "category_id=?",
                new String[]{String.valueOf(categoryId)}, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String questionText = cursor.getString(cursor.getColumnIndexOrThrow("question_text"));
                String option1 = cursor.getString(cursor.getColumnIndexOrThrow("option1"));
                String option2 = cursor.getString(cursor.getColumnIndexOrThrow("option2"));
                String option3 = cursor.getString(cursor.getColumnIndexOrThrow("option3"));
                String option4 = cursor.getString(cursor.getColumnIndexOrThrow("option4"));
                String correctAnswer = cursor.getString(cursor.getColumnIndexOrThrow("correct_answer"));

                Question q = new Question(id, questionText, option1, option2, option3, option4, correctAnswer, categoryId, "");

                questionList.add(q);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return questionList;
    }

    // Get category ID by name
    public int getCategoryIdByName(String categoryName) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        int categoryId = -1;

        Cursor cursor = db.rawQuery("SELECT id FROM Categories WHERE name = ?", new String[]{categoryName});
        if (cursor.moveToFirst()) {
            categoryId = cursor.getInt(0);
        }

        cursor.close();
        db.close();
        return categoryId;
    }
}
